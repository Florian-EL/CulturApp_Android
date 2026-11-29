package com.example.culturapp_android.ui.theme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.culturapp_android.data.Manga

enum class MangaSortOption(val label: String) {
    INIT("Initialisation"),
    TITLE_ASC("Titre (A-Z)"),
    TITLE_DESC("Titre (Z-A)"),
    NOTE_DESC("Note (Décroissante)"),
    NOTE_ASC("Note (Croissante)"),
}

@Composable
fun MangaScreen(
    manga: List<Manga>,
    imagesVersion: Int = 0,
    onSaveManga: ((Manga) -> Unit)? = null,
    onDeleteManga: ((Manga) -> Unit)? = null
) {
    var selectedManga by remember { mutableStateOf<Manga?>(null) }
    var editingManga by remember { mutableStateOf<Manga?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedGroupTitle by remember { mutableStateOf<String?>(null) }
    var sortOption by remember { mutableStateOf(MangaSortOption.INIT) }
    var menuExpanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val sortedManga = remember(manga, sortOption) {
        when (sortOption) {
            MangaSortOption.INIT -> manga.sortedWith(
                compareBy<Manga> { it.etat ?: "" }.thenBy { it.updated }.thenBy { it.titre })
            MangaSortOption.TITLE_ASC -> manga.sortedBy { it.titre_principal ?: it.titre ?: "" }
            MangaSortOption.TITLE_DESC -> manga.sortedByDescending {
                it.titre_principal ?: it.titre ?: ""
            }

            MangaSortOption.NOTE_DESC -> manga.sortedByDescending { it.note ?: 0f }
            MangaSortOption.NOTE_ASC -> manga.sortedBy { it.note ?: 0f }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Manga (${manga.size})",
                    style = MaterialTheme.typography.headlineSmall
                )

                Box {
                    OutlinedButton(onClick = { menuExpanded = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Sort,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Trier")
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        MangaSortOption.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                onClick = {
                                    sortOption = option
                                    menuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            val groupedMangas = remember(sortedManga) {
                sortedManga.groupBy {
                    it.titre_principal?.takeIf { t -> t.isNotBlank() } ?: it.titre ?: "Sans titre"
                }
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                groupedMangas.entries.forEach { (principalTitle, groupList) ->
                    if (shouldGroup(groupList)) {
                        item(key = "group_$principalTitle") {
                            val prioritized =
                                remember(groupList) { getPrioritizedGroupList(groupList) }
                            val coverFiles = prioritized.map { item ->
                                getCoverImageFile(context, item.id, item.titre, "manga")
                            }
                            val avgNote =
                                groupList.mapNotNull { it.note }.takeIf { it.isNotEmpty() }
                                    ?.average()?.toFloat()

                            GroupedMediaCard(
                                title = principalTitle,
                                itemsCount = groupList.size,
                                coverFiles = coverFiles,
                                note = avgNote,
                                onClick = { selectedGroupTitle = principalTitle }
                            )
                        }
                    } else {
                        items(groupList, key = { it.id ?: it.hashCode() }) { mangaItem ->
                            val coverFile = remember(
                                mangaItem.id,
                                mangaItem.titre,
                                mangaItem.titre_principal,
                                mangaItem.titre_secondaire,
                                imagesVersion
                            ) {
                                getCoverImageFile(context, mangaItem.id, mangaItem.titre, "manga")
                            }
                            MediaCard(
                                title = mangaItem.titre_principal,
                                secondtitre = mangaItem.titre_secondaire,
                                note = mangaItem.note,
                                nbEpVu = mangaItem.ep_act,
                                nbEpTot = mangaItem.nb_ep_tot,
                                coverFile = coverFile,
                                onClick = { selectedManga = mangaItem }
                            )
                        }
                    }
                }
            }
        }

        if (onSaveManga != null) {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Ajouter un manga")
            }
        }
    }

    if (showAddDialog && onSaveManga != null) {
        AddEditMangaDialog(
            manga = null,
            onDismiss = { showAddDialog = false },
            onSave = { newManga ->
                onSaveManga(newManga)
                showAddDialog = false
            }
        )
    }

    editingManga?.let { mangaToEdit ->
        if (onSaveManga != null) {
            AddEditMangaDialog(
                manga = mangaToEdit,
                onDismiss = { editingManga = null },
                onSave = { updatedManga ->
                    onSaveManga(updatedManga)
                    editingManga = null
                    selectedManga = null
                }
            )
        }
    }

    selectedGroupTitle?.let { groupTitle ->
        val rawGroupList = sortedManga.filter {
            (it.titre_principal?.takeIf { t -> t.isNotBlank() } ?: it.titre
            ?: "Sans titre") == groupTitle
        }
        var dialogSortOption by remember(groupTitle) { mutableStateOf(MangaSortOption.INIT) }
        var dialogMenuExpanded by remember { mutableStateOf(false) }

        val sortedGroupList = remember(rawGroupList, dialogSortOption) {
            when (dialogSortOption) {
                MangaSortOption.INIT -> rawGroupList.sortedWith(
                    compareBy<Manga> { it.etat ?: "" }.thenBy { it.updated }.thenBy { it.titre })

                MangaSortOption.TITLE_ASC -> rawGroupList.sortedBy {
                    it.titre ?: it.titre_secondaire ?: ""
                }

                MangaSortOption.TITLE_DESC -> rawGroupList.sortedByDescending {
                    it.titre ?: it.titre_secondaire ?: ""
                }

                MangaSortOption.NOTE_DESC -> rawGroupList.sortedByDescending { it.note ?: 0f }
                MangaSortOption.NOTE_ASC -> rawGroupList.sortedBy { it.note ?: 0f }
            }
        }

        Dialog(onDismissRequest = { selectedGroupTitle = null }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.9f)
                    .padding(8.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = groupTitle,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(onClick = { selectedGroupTitle = null }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Fermer")
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box {
                            OutlinedButton(onClick = { dialogMenuExpanded = true }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Sort,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = "Trier")
                            }

                            DropdownMenu(
                                expanded = dialogMenuExpanded,
                                onDismissRequest = { dialogMenuExpanded = false }
                            ) {
                                MangaSortOption.entries.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option.label) },
                                        onClick = {
                                            dialogSortOption = option
                                            dialogMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(sortedGroupList) { mangaItem ->
                            val coverFile =
                                getCoverImageFile(context, mangaItem.id, mangaItem.titre, "manga")
                            MediaCard(
                                title = mangaItem.titre_principal,
                                secondtitre = mangaItem.titre_secondaire,
                                note = mangaItem.note,
                                nbEpVu = mangaItem.ep_act,
                                nbEpTot = mangaItem.nb_ep_tot,
                                coverFile = coverFile,
                                onClick = { selectedManga = mangaItem }
                            )
                        }
                    }
                }
            }
        }
    }

    selectedManga?.let { mangaItem ->
        val coverFile = getCoverImageFile(context, mangaItem.id, mangaItem.titre, "manga")
        val details = listOf(
            "Auteur" to mangaItem.auteur,
            "Type" to mangaItem.type,
            "Genre" to mangaItem.genre,
            "État" to mangaItem.etat,
            "Mis à jour" to mangaItem.updated,
            "Nombre Lecture" to mangaItem.nb_vu?.takeIf { it > 0 }?.toString(),
            "Note" to (mangaItem.note?.takeIf { it > 0 }?.let { "%.2f / 20".format(it) }),
            "Épisodes" to "${mangaItem.ep_act}/${mangaItem.nb_ep_tot}",
            "Suite d'un autre format" to mangaItem.lu_suite,
            "Épisodes début" to mangaItem.ep_deb?.toString(),
            "Site" to mangaItem.site,
            "Notice" to mangaItem.notice
        )
        DetailDialog(
            title = mangaItem.titre ?: "Détails du manga",
            details = details,
            coverFile = coverFile,
            onDismiss = { selectedManga = null },
            onEdit = if (onSaveManga != null) {
                { editingManga = mangaItem }
            } else null,
            onDelete = if (onDeleteManga != null) {
                {
                    onDeleteManga(mangaItem)
                    selectedManga = null
                }
            } else null
        )
    }
}
