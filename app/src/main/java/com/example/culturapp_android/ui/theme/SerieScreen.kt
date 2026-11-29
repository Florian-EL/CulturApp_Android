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
import com.example.culturapp_android.data.Serie

enum class SerieSortOption(val label: String) {
    INIT("Initialisation"),
    TITLE_ASC("Titre (A-Z)"),
    TITLE_DESC("Titre (Z-A)"),
    NOTE_DESC("Note (Décroissante)"),
    NOTE_ASC("Note (Croissante)"),
}

@Composable
fun SerieScreen(
    serie: List<Serie>,
    imagesVersion: Int = 0,
    onSaveSerie: ((Serie) -> Unit)? = null,
    onDeleteSerie: ((Serie) -> Unit)? = null
) {
    var selectedSerie by remember { mutableStateOf<Serie?>(null) }
    var editingSerie by remember { mutableStateOf<Serie?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedGroupTitle by remember { mutableStateOf<String?>(null) }
    var sortOption by remember { mutableStateOf(SerieSortOption.INIT) }
    var menuExpanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val sortedSerie = remember(serie, sortOption) {
        when (sortOption) {
            SerieSortOption.INIT -> serie.sortedWith(
                compareBy<Serie> { it.updated ?: "" }.thenBy { it.etat }.thenBy { it.priorite }
                    .thenBy { it.titre })
            SerieSortOption.TITLE_ASC -> serie.sortedBy { it.titre_principal ?: it.titre ?: "" }
            SerieSortOption.TITLE_DESC -> serie.sortedByDescending {
                it.titre_principal ?: it.titre ?: ""
            }

            SerieSortOption.NOTE_DESC -> serie.sortedByDescending { it.note ?: 0f }
            SerieSortOption.NOTE_ASC -> serie.sortedBy { it.note ?: 0f }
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
                    text = "Séries (${serie.size})",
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
                        SerieSortOption.entries.forEach { option ->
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

            val groupedSeries = remember(sortedSerie) {
                sortedSerie.groupBy {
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
                groupedSeries.entries.forEach { (principalTitle, groupList) ->
                    if (shouldGroup(groupList)) {
                        item(key = "group_$principalTitle") {
                            val prioritized =
                                remember(groupList) { getPrioritizedGroupList(groupList) }
                            val coverFiles = prioritized.map { item ->
                                getCoverImageFile(context, item.id, item.titre, "serie")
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
                        items(groupList, key = { it.id ?: it.hashCode() }) { serieItem ->
                            val coverFile = remember(
                                serieItem.id,
                                serieItem.titre,
                                serieItem.titre_principal,
                                serieItem.titre_secondaire,
                                imagesVersion
                            ) {
                                getCoverImageFile(context, serieItem.id, serieItem.titre, "serie")
                            }
                            MediaCard(
                                title = serieItem.titre_principal,
                                secondtitre = serieItem.titre_secondaire,
                                note = serieItem.note,
                                nbEpVu = serieItem.nb_ep_vu,
                                nbEpTot = serieItem.nb_ep_tot,
                                coverFile = coverFile,
                                onClick = { selectedSerie = serieItem }
                            )
                        }
                    }
                }
            }
        }

        if (onSaveSerie != null) {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Ajouter une série")
            }
        }
    }

    if (showAddDialog && onSaveSerie != null) {
        AddEditSerieDialog(
            serie = null,
            onDismiss = { showAddDialog = false },
            onSave = { newSerie ->
                onSaveSerie(newSerie)
                showAddDialog = false
            }
        )
    }

    editingSerie?.let { serieToEdit ->
        if (onSaveSerie != null) {
            AddEditSerieDialog(
                serie = serieToEdit,
                onDismiss = { editingSerie = null },
                onSave = { updatedSerie ->
                    onSaveSerie(updatedSerie)
                    editingSerie = null
                    selectedSerie = null
                }
            )
        }
    }

    selectedGroupTitle?.let { groupTitle ->
        val rawGroupList = sortedSerie.filter {
            (it.titre_principal?.takeIf { t -> t.isNotBlank() } ?: it.titre
            ?: "Sans titre") == groupTitle
        }
        var dialogSortOption by remember(groupTitle) { mutableStateOf(SerieSortOption.INIT) }
        var dialogMenuExpanded by remember { mutableStateOf(false) }

        val sortedGroupList = remember(rawGroupList, dialogSortOption) {
            when (dialogSortOption) {
                SerieSortOption.INIT -> rawGroupList.sortedWith(
                    compareBy<Serie> { it.updated ?: "" }.thenBy { it.etat }.thenBy { it.priorite }
                        .thenBy { it.titre })

                SerieSortOption.TITLE_ASC -> rawGroupList.sortedBy {
                    it.titre ?: it.titre_secondaire ?: ""
                }

                SerieSortOption.TITLE_DESC -> rawGroupList.sortedByDescending {
                    it.titre ?: it.titre_secondaire ?: ""
                }

                SerieSortOption.NOTE_DESC -> rawGroupList.sortedByDescending { it.note ?: 0f }
                SerieSortOption.NOTE_ASC -> rawGroupList.sortedBy { it.note ?: 0f }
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
                                SerieSortOption.entries.forEach { option ->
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
                        items(sortedGroupList) { serieItem ->
                            val coverFile =
                                getCoverImageFile(context, serieItem.id, serieItem.titre, "serie")
                            MediaCard(
                                title = serieItem.titre_principal,
                                secondtitre = serieItem.titre_secondaire,
                                note = serieItem.note,
                                nbEpVu = serieItem.nb_ep_vu,
                                nbEpTot = serieItem.nb_ep_tot,
                                coverFile = coverFile,
                                onClick = { selectedSerie = serieItem }
                            )
                        }
                    }
                }
            }
        }
    }

    selectedSerie?.let { serieItem ->
        val coverFile = getCoverImageFile(context, serieItem.id, serieItem.titre, "serie")
        val details = listOf(
            "Studio" to serieItem.studio,
            "Type" to serieItem.type,
            "Genre" to serieItem.genre,
            "VO" to serieItem.vo,
            "État" to serieItem.etat,
            "Mis à jour" to serieItem.updated,
            "Sortie" to serieItem.sortie,
            "Note" to (serieItem.note?.takeIf { it > 0 }?.let { "%.2f / 20".format(it) }),
            "Nombre Visionnage" to serieItem.nb_vu?.takeIf { it > 0 }?.toString(),
            "Épisodes" to "${serieItem.nb_ep_vu}/${serieItem.nb_ep_tot}",
            "Priorité" to serieItem.priorite?.takeIf { it > 0 }?.toString(),
            "Notice" to serieItem.notice
        )
        DetailDialog(
            title = serieItem.titre ?: "Détails de la série",
            details = details,
            coverFile = coverFile,
            onDismiss = { selectedSerie = null },
            onEdit = if (onSaveSerie != null) {
                { editingSerie = serieItem }
            } else null,
            onDelete = if (onDeleteSerie != null) {
                {
                    onDeleteSerie(serieItem)
                    selectedSerie = null
                }
            } else null
        )
    }
}
