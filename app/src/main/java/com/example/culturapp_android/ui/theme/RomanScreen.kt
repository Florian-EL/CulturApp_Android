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
import com.example.culturapp_android.data.Roman

enum class RomanSortOption(val label: String) {
    INIT("Initialisation"),
    TITLE_ASC("Titre (A-Z)"),
    TITLE_DESC("Titre (Z-A)"),
    NOTE_DESC("Note (Décroissante)"),
    NOTE_ASC("Note (Croissante)"),
}

@Composable
fun RomanScreen(
    roman: List<Roman>,
    imagesVersion: Int = 0,
    onSaveRoman: ((Roman) -> Unit)? = null,
    onDeleteRoman: ((Roman) -> Unit)? = null
) {
    var selectedRoman by remember { mutableStateOf<Roman?>(null) }
    var editingRoman by remember { mutableStateOf<Roman?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedGroupTitle by remember { mutableStateOf<String?>(null) }
    var sortOption by remember { mutableStateOf(RomanSortOption.INIT) }
    var menuExpanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val sortedRoman = remember(roman, sortOption) {
        when (sortOption) {
            RomanSortOption.INIT -> roman.sortedWith(
                compareBy<Roman> { it.etat ?: "" }.thenBy { it.updated ?: "" }.thenBy { it.titre })
            RomanSortOption.TITLE_ASC -> roman.sortedBy { it.titre_principal ?: it.titre ?: "" }
            RomanSortOption.TITLE_DESC -> roman.sortedByDescending {
                it.titre_principal ?: it.titre ?: ""
            }

            RomanSortOption.NOTE_DESC -> roman.sortedByDescending { it.note ?: 0f }
            RomanSortOption.NOTE_ASC -> roman.sortedBy { it.note ?: 0f }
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
                    text = "Roman (${roman.size})",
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
                        RomanSortOption.entries.forEach { option ->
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

            val groupedRomans = remember(sortedRoman) {
                sortedRoman.groupBy {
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
                groupedRomans.entries.forEach { (principalTitle, groupList) ->
                    if (shouldGroup(groupList)) {
                        item(key = "group_$principalTitle") {
                            val prioritized =
                                remember(groupList) { getPrioritizedGroupList(groupList) }
                            val coverFiles = prioritized.map { item ->
                                getCoverImageFile(context, item.id, item.titre, "roman")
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
                        items(groupList, key = { it.id ?: it.hashCode() }) { romanItem ->
                            val coverFile = remember(
                                romanItem.id,
                                romanItem.titre,
                                romanItem.titre_principal,
                                romanItem.titre_secondaire,
                                imagesVersion
                            ) {
                                getCoverImageFile(context, romanItem.id, romanItem.titre, "roman")
                            }
                            MediaCard(
                                title = romanItem.titre_principal,
                                secondtitre = romanItem.titre_secondaire,
                                note = romanItem.note,
                                nbEpVu = romanItem.nb_ep_vu,
                                nbEpTot = romanItem.nb_ep_tot,
                                coverFile = coverFile,
                                onClick = { selectedRoman = romanItem }
                            )
                        }
                    }
                }
            }
        }

        if (onSaveRoman != null) {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Ajouter un roman")
            }
        }
    }

    if (showAddDialog && onSaveRoman != null) {
        AddEditRomanDialog(
            roman = null,
            onDismiss = { showAddDialog = false },
            onSave = { newRoman ->
                onSaveRoman(newRoman)
                showAddDialog = false
            }
        )
    }

    editingRoman?.let { romanToEdit ->
        if (onSaveRoman != null) {
            AddEditRomanDialog(
                roman = romanToEdit,
                onDismiss = { editingRoman = null },
                onSave = { updatedRoman ->
                    onSaveRoman(updatedRoman)
                    editingRoman = null
                    selectedRoman = null
                }
            )
        }
    }

    selectedGroupTitle?.let { groupTitle ->
        val rawGroupList = sortedRoman.filter {
            (it.titre_principal?.takeIf { t -> t.isNotBlank() } ?: it.titre
            ?: "Sans titre") == groupTitle
        }
        var dialogSortOption by remember(groupTitle) { mutableStateOf(RomanSortOption.INIT) }
        var dialogMenuExpanded by remember { mutableStateOf(false) }

        val sortedGroupList = remember(rawGroupList, dialogSortOption) {
            when (dialogSortOption) {
                RomanSortOption.INIT -> rawGroupList.sortedWith(
                    compareBy<Roman> { it.etat ?: "" }.thenBy { it.updated ?: "" }
                        .thenBy { it.titre })

                RomanSortOption.TITLE_ASC -> rawGroupList.sortedBy {
                    it.titre ?: it.titre_secondaire ?: ""
                }

                RomanSortOption.TITLE_DESC -> rawGroupList.sortedByDescending {
                    it.titre ?: it.titre_secondaire ?: ""
                }

                RomanSortOption.NOTE_DESC -> rawGroupList.sortedByDescending { it.note ?: 0f }
                RomanSortOption.NOTE_ASC -> rawGroupList.sortedBy { it.note ?: 0f }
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
                                RomanSortOption.entries.forEach { option ->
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
                        items(sortedGroupList) { romanItem ->
                            val coverFile =
                                getCoverImageFile(context, romanItem.id, romanItem.titre, "roman")
                            MediaCard(
                                title = romanItem.titre_principal,
                                secondtitre = romanItem.titre_secondaire,
                                note = romanItem.note,
                                nbEpVu = romanItem.nb_ep_vu,
                                nbEpTot = romanItem.nb_ep_tot,
                                coverFile = coverFile,
                                onClick = { selectedRoman = romanItem }
                            )
                        }
                    }
                }
            }
        }
    }

    selectedRoman?.let { romanItem ->
        val coverFile = getCoverImageFile(context, romanItem.id, romanItem.titre, "roman")
        val details = listOf(
            "Auteur" to romanItem.auteur,
            "Type" to romanItem.type,
            "Genre" to romanItem.genre,
            "État" to romanItem.etat,
            "Mis à jour" to romanItem.updated,
            "Possédé" to romanItem.possede,
            "Note" to (romanItem.note?.takeIf { it > 0 }?.let { "%.2f / 20".format(it) }),
            "Nombre Lecture" to romanItem.nb_vu?.takeIf { it > 0 }?.toString(),
            "Livres" to "${romanItem.nb_ep_vu}/${romanItem.nb_ep_tot}",
            "Notice" to romanItem.notice
        )
        DetailDialog(
            title = romanItem.titre ?: "Détails du roman",
            details = details,
            coverFile = coverFile,
            onDismiss = { selectedRoman = null },
            onEdit = if (onSaveRoman != null) {
                { editingRoman = romanItem }
            } else null,
            onDelete = if (onDeleteRoman != null) {
                {
                    onDeleteRoman(romanItem)
                    selectedRoman = null
                }
            } else null
        )
    }
}
