package com.example.culturapp_android.ui.theme

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.culturapp_android.data.Film
import com.example.culturapp_android.data.Manga
import com.example.culturapp_android.data.Roman
import com.example.culturapp_android.data.Serie
import com.example.culturapp_android.data.Wattpad
import com.example.culturapp_android.data.Webtoon


private fun String?.sanitizeString(): String? {
    val trimmed = (this ?: "").trim()
    return if (trimmed.isEmpty() || trimmed.equals("None", ignoreCase = true) || trimmed.equals("null", ignoreCase = true) || trimmed.equals("0", ignoreCase = true)) null else trimmed
}

val TYPE_OPTIONS = listOf(
    "FILM", "ANIME", "DOCUMENTAIRE",
    "S_SERIE", "S_FILM", "S_ANIME", "S_DOCUMENTAIRE", "S_KDRAMA",
    "P_ROMAN", "P_MANGA", "P_MANHWA", "P_ROMAN-G", "P_MANHUA", "P_BD",
    "ROMAN", "MANGA", "MANHWA", "MANHUA",
    "WEBTOON",
    "WATTPAD", "NOCTELLER"
)

val GENRE_OPTIONS = listOf(
    "BL", "Comedy", "Animation", "Romance", "SF", "Sport", "Horreur", "Guerre",
    "Historique", "Fantastique", "Voyage", "Réalisme", "Musique", "Slice of Life",
    "Espionnage", "Art", "Action", "Policier", "Art martiaux", "Post apocalyptique"
)

val VO_OPTIONS = listOf(
    "FRA", "ENG", "JAP", "CHI", "KOR", "NVG", "THAI", "IND"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownMenuField(
    label: String,
    selectedValue: String,
    options: List<String>,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedValue,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onValueChange(option)
                        expanded = false
                    }
                )
            }
        }
    }
}


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MultiYearSelector(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    startYear: Int = 2000,
    endYear: Int = java.time.LocalDate.now().year
) {
    val selectedYears = remember(value) {
        value.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
    }

    val years = (endYear downTo startYear).toList()

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Année vu",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        if (selectedYears.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                val indexedYears = selectedYears.mapIndexed { index, year -> index to year }
                    .sortedByDescending { it.second }

                for ((index, year) in indexedYears) {
                    InputChip(
                        selected = true,
                        onClick = { },
                        label = { Text(year.toString()) },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Supprimer $year",
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable {
                                        val mutable = selectedYears.toMutableList()
                                        mutable.removeAt(index)
                                        onValueChange(mutable.sortedDescending().joinToString(", "))
                                    }
                            )
                        }
                    )
                }
            }
        }

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(years) { year ->
                val count = selectedYears.count { it == year }
                val selected = count > 0

                val backgroundColor = if (selected)
                    MaterialTheme.colorScheme.primaryContainer
                else
                    MaterialTheme.colorScheme.surfaceVariant

                val textColor = if (selected)
                    MaterialTheme.colorScheme.onPrimaryContainer
                else
                    MaterialTheme.colorScheme.onSurfaceVariant

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = backgroundColor,
                    modifier = Modifier
                        .clickable {
                            val newYears = (selectedYears + year).sortedDescending()
                            onValueChange(newYears.joinToString(", "))
                        }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = year.toString(),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = textColor
                        )
                        if (count > 1) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = count.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun NumberCounter(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    minValue: Int = 0,
    maxValue: Int = Int.MAX_VALUE,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 2,
            textAlign = TextAlign.Center
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            IconButton(
                onClick = {
                    onValueChange((value - 1).coerceAtLeast(minValue))
                },
                enabled = value > minValue
            ) {
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "Diminuer"
                )
            }

            Text(
                text = value.toString(),
                style = MaterialTheme.typography.titleLarge
            )

            IconButton(
                onClick = {
                    onValueChange((value + 1).coerceAtMost(maxValue))
                },
                enabled = value < maxValue
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Augmenter"
                )
            }
        }
    }
}



@Composable
fun AddEditFilmDialog(
    film: Film? = null,
    onDismiss: () -> Unit,
    onSave: (Film) -> Unit
) {
    var titrePrincipal by remember { mutableStateOf(film?.titre_principal ?: "") }
    var titreSecondaire by remember { mutableStateOf(film?.titre_secondaire ?: "") }
    var note by remember { mutableFloatStateOf(film?.note ?: 0f) }
    var type by remember { mutableStateOf(film?.type ?: "") }
    var genre by remember { mutableStateOf(film?.genre ?: "") }
    var vo by remember { mutableStateOf(film?.vo ?: "") }
    var cinema by remember { mutableStateOf(film?.cinema ?: "") }
    var nbEpVu by remember { mutableIntStateOf(film?.nb_ep_vu ?: 0) }
    var nbEpTot by remember { mutableIntStateOf(film?.nb_ep_tot ?: 0) }
    var updated by remember { mutableStateOf(film?.updated ?: "") }
    var anneeVu by remember { mutableStateOf(film?.annee_vu ?: "") }
    var sortie by remember { mutableStateOf(film?.sortie ?: "") }
    var notice by remember { mutableStateOf(film?.notice ?: "") }

    val context = LocalContext.current
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    val existingCoverFile = remember(titrePrincipal, titreSecondaire, film?.id) {
        getCoverImageFile(context, film?.id, titrePrincipal.ifBlank { film?.titre }, "film")
    }
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .imePadding()
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = if (film == null) "Ajouter un Film" else "Modifier le Film",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(90.dp, 120.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { imagePickerLauncher.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {
                            val displayModel = selectedImageUri ?: existingCoverFile
                            if (displayModel != null) {
                                AsyncImage(
                                    model = ImageRequest.Builder(context)
                                        .data(displayModel)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = "Image de couverture",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Charger",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Image",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        OutlinedButton(onClick = { imagePickerLauncher.launch("image/*") }) {
                            Text(if (selectedImageUri != null || (existingCoverFile != null && existingCoverFile.exists())) "Changer l'image" else "Charger une image")
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = titrePrincipal,
                        onValueChange = { titrePrincipal = it },
                        label = { Text("Titre principal") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = titreSecondaire,
                        onValueChange = { titreSecondaire = it },
                        label = { Text("Titre secondaire") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Column(
                        modifier = Modifier.padding(horizontal = 2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Note",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Spacer(Modifier.weight(1f))

                            Text(
                                text = "%.2f / 20".format(note),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    note = (note - 0.25f).coerceAtLeast(0f)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = "Diminuer"
                                )
                            }

                            Slider(
                                modifier = Modifier.weight(1f),
                                value = note,
                                onValueChange = { note = it },
                                valueRange = 0f..20f,
                                steps = 79
                            )

                            IconButton(
                                onClick = {
                                    note = (note + 0.25f).coerceAtMost(20f)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Augmenter"
                                )
                            }
                        }
                    }


                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NumberCounter(
                            label = "Épisodes vus",
                            value = nbEpVu,
                            onValueChange = { nbEpVu = it },
                            maxValue = nbEpTot,
                            modifier = Modifier.weight(1f)
                        )

                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    MultiYearSelector(
                        value = anneeVu,
                        onValueChange = { anneeVu = it }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Column {
                        Text("Cinéma")

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("OUI", "NON").forEach { option ->
                                OutlinedButton(
                                    onClick = { cinema = option },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(
                                        horizontal = 4.dp,
                                        vertical = 4.dp
                                    ),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (cinema == option)
                                            MaterialTheme.colorScheme.primaryContainer
                                        else
                                            Color.Transparent
                                    )
                                ) {
                                    Text(
                                        option,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Column {
                        Text("Statut mise à jour")

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("PAS SORTI", "EN COURS", "SORTI").forEach { status ->
                                OutlinedButton(
                                    onClick = { updated = status },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(
                                        horizontal = 4.dp,
                                        vertical = 4.dp
                                    ),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (updated == status)
                                            MaterialTheme.colorScheme.primaryContainer
                                        else
                                            Color.Transparent
                                    )
                                ) {
                                    Text(
                                        status,
                                        maxLines = 2,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    DropdownMenuField(
                        label = "Type",
                        selectedValue = type,
                        options = TYPE_OPTIONS,
                        onValueChange = { type = it }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    DropdownMenuField(
                        label = "Genre",
                        selectedValue = genre,
                        options = GENRE_OPTIONS,
                        onValueChange = { genre = it }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    DropdownMenuField(
                        label = "VO / Langue",
                        selectedValue = vo,
                        options = VO_OPTIONS,
                        onValueChange = { vo = it }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = sortie,
                        onValueChange = { sortie = it },
                        label = { Text("Sortie") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = notice,
                        onValueChange = { notice = it },
                        label = { Text("Notice / Commentaire") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismiss) {
                        Text("Annuler")
                    }
                    Spacer(modifier = Modifier.padding(start = 8.dp))
                    Button(
                        onClick = {
                            saveCoverImageForMedia(
                                context = context,
                                sourceUri = selectedImageUri,
                                existingCoverFile = existingCoverFile,
                                titrePrincipal = titrePrincipal,
                                titreSecondaire = titreSecondaire,
                                dataType = "film"
                            )
                            val newFilm = Film(
                                id = film?.id,
                                titre = film?.titre,
                                note = note.takeIf { it > 0f },
                                type = type.sanitizeString(),
                                genre = genre.sanitizeString(),
                                vo = vo.sanitizeString(),
                                cinema = cinema,
                                updated = updated.sanitizeString(),
                                etat = null,
                                annee_vu = anneeVu.sanitizeString(),
                                nb_vu = null,
                                sortie = sortie.sanitizeString(),
                                nb_ep_vu = nbEpVu,
                                nb_ep_res = null,
                                nb_ep_tot = nbEpTot,
                                notice = notice.sanitizeString(),
                                titre_principal = titrePrincipal.sanitizeString(),
                                titre_secondaire = titreSecondaire.sanitizeString()
                            )
                            onSave(newFilm)
                        }
                    ) {
                        Text("Enregistrer")
                    }
                }
            }
        }
    }
}

@Composable
fun AddEditMangaDialog(
    manga: Manga? = null,
    onDismiss: () -> Unit,
    onSave: (Manga) -> Unit
) {
    var titrePrincipal by remember { mutableStateOf(manga?.titre_principal ?: "") }
    var titreSecondaire by remember { mutableStateOf(manga?.titre_secondaire ?: "") }
    var auteur by remember { mutableStateOf(manga?.auteur ?: "") }
    var note by remember { mutableFloatStateOf(manga?.note ?: 0f) }
    var type by remember { mutableStateOf(manga?.type ?: "") }
    var genre by remember { mutableStateOf(manga?.genre ?: "") }
    var vo by remember { mutableStateOf(manga?.vo ?: "") }
    var epDeb by remember { mutableIntStateOf(manga?.ep_deb ?: 0) }
    var nbEpVu by remember { mutableIntStateOf(manga?.nb_ep_vu ?: manga?.ep_act ?: 0) }
    var nbEpAct by remember { mutableIntStateOf(manga?.ep_act ?: 0) }
    var nbEpTot by remember { mutableIntStateOf(manga?.nb_ep_tot ?: 0) }
    var updated by remember { mutableStateOf(manga?.updated ?: "") }
    var site by remember { mutableStateOf(manga?.site ?: "") }
    var luSuite by remember { mutableStateOf(manga?.lu_suite ?: "") }
    var notice by remember { mutableStateOf(manga?.notice ?: "") }

    val context = LocalContext.current
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    val existingCoverFile = remember(titrePrincipal, titreSecondaire, manga?.id) {
        getCoverImageFile(context, manga?.id, titrePrincipal.ifBlank { manga?.titre }, "manga")
    }
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .imePadding()
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = if (manga == null) "Ajouter un Manga" else "Modifier le Manga",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(90.dp, 120.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { imagePickerLauncher.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {
                            val displayModel = selectedImageUri ?: existingCoverFile
                            if (displayModel != null) {
                                AsyncImage(
                                    model = ImageRequest.Builder(context)
                                        .data(displayModel)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = "Image de couverture",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Charger",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Image",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            OutlinedButton(onClick = { imagePickerLauncher.launch("image/*") }) {
                                Text(if (selectedImageUri != null || (existingCoverFile != null && existingCoverFile.exists())) "Changer l'image" else "Charger une image")
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Format: titreprincipal - titre secondaire_manga",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = titrePrincipal,
                        onValueChange = { titrePrincipal = it },
                        label = { Text("Titre principal") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = titreSecondaire,
                        onValueChange = { titreSecondaire = it },
                        label = { Text("Titre secondaire") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = auteur,
                        onValueChange = { auteur = it },
                        label = { Text("Auteur") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Column(
                        modifier = Modifier.padding(horizontal = 2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Note",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Spacer(Modifier.weight(1f))

                            Text(
                                text = "%.2f / 20".format(note),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    note = (note - 0.25f).coerceAtLeast(0f)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = "Diminuer"
                                )
                            }

                            Slider(
                                modifier = Modifier.weight(1f),
                                value = note,
                                onValueChange = { note = it },
                                valueRange = 0f..20f,
                                steps = 79
                            )

                            IconButton(
                                onClick = {
                                    note = (note + 0.25f).coerceAtMost(20f)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Augmenter"
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NumberCounter(
                            label = "Chapitre Début",
                            value = epDeb,
                            onValueChange = { epDeb = it },
                            maxValue = nbEpTot,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NumberCounter(
                            label = "Chapitre actuel",
                            value = nbEpAct,
                            onValueChange = { nbEpAct = it },
                            maxValue = nbEpTot,
                            modifier = Modifier.weight(1f)
                        )

                        NumberCounter(
                            label = "Chapitre total",
                            value = nbEpTot,
                            onValueChange = {
                                nbEpTot = it
                                nbEpVu = nbEpVu.coerceAtMost(it)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Column {
                        Text("Statut mise à jour")

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("PAS SORTI", "EN COURS", "SORTI").forEach { status ->
                                OutlinedButton(
                                    onClick = { updated = status },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(
                                        horizontal = 4.dp,
                                        vertical = 4.dp
                                    ),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (updated == status)
                                            MaterialTheme.colorScheme.primaryContainer
                                        else
                                            Color.Transparent
                                    )
                                ) {
                                    Text(
                                        status,
                                        maxLines = 2,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    DropdownMenuField(
                        label = "Type",
                        selectedValue = type,
                        options = TYPE_OPTIONS,
                        onValueChange = { type = it }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    DropdownMenuField(
                        label = "Genre",
                        selectedValue = genre,
                        options = GENRE_OPTIONS,
                        onValueChange = { genre = it }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    DropdownMenuField(
                        label = "VO / Langue",
                        selectedValue = vo,
                        options = VO_OPTIONS,
                        onValueChange = { vo = it }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = site,
                        onValueChange = { site = it },
                        label = { Text("Site / Plateforme") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = notice,
                        onValueChange = { notice = it },
                        label = { Text("Notice") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismiss) {
                        Text("Annuler")
                    }
                    Spacer(modifier = Modifier.padding(start = 8.dp))
                    Button(
                        onClick = {
                            saveCoverImageForMedia(
                                context = context,
                                sourceUri = selectedImageUri,
                                existingCoverFile = existingCoverFile,
                                titrePrincipal = titrePrincipal,
                                titreSecondaire = titreSecondaire,
                                dataType = "manga"
                            )
                            val newManga = Manga(
                                id = manga?.id,
                                titre = manga?.titre,
                                auteur = auteur.sanitizeString(),
                                note = note.takeIf { it > 0f },
                                type = type.sanitizeString(),
                                vo = vo.sanitizeString(),
                                genre = genre.sanitizeString(),
                                lu_suite = luSuite.sanitizeString(),
                                updated = updated.sanitizeString(),
                                etat = null,
                                nb_vu = null,
                                ep_deb = epDeb.takeIf { it > 0 },
                                ep_act = nbEpAct,
                                nb_ep_res = null,
                                site = site.sanitizeString(),
                                nb_ep_tot = nbEpTot,
                                nb_ep_vu = nbEpAct + epDeb,
                                notice = notice.sanitizeString(),
                                titre_principal = titrePrincipal.sanitizeString(),
                                titre_secondaire = titreSecondaire.sanitizeString()
                            )
                            onSave(newManga)
                        }
                    ) {
                        Text("Enregistrer")
                    }
                }
            }
        }
    }
}

@Composable
fun AddEditSerieDialog(
    serie: Serie? = null,
    onDismiss: () -> Unit,
    onSave: (Serie) -> Unit
) {
    var titrePrincipal by remember { mutableStateOf(serie?.titre_principal ?: "") }
    var titreSecondaire by remember { mutableStateOf(serie?.titre_secondaire ?: "") }
    var note by remember { mutableFloatStateOf(serie?.note ?: 0f) }
    var sortie by remember { mutableStateOf(serie?.sortie ?: "") }
    var priorite by remember { mutableIntStateOf(serie?.priorite ?: 0) }
    var type by remember { mutableStateOf(serie?.type ?: "") }
    var genre by remember { mutableStateOf(serie?.genre ?: "") }
    var vo by remember { mutableStateOf(serie?.vo ?: "") }
    var nbEpVu by remember { mutableIntStateOf(serie?.nb_ep_vu ?: 0) }
    var nbEpTot by remember { mutableIntStateOf(serie?.nb_ep_tot ?: 0) }
    var updated by remember { mutableStateOf(serie?.updated ?: "") }
    var studio by remember { mutableStateOf(serie?.studio ?: "") }
    var notice by remember { mutableStateOf(serie?.notice ?: "") }

    val context = LocalContext.current
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    val existingCoverFile = remember(titrePrincipal, titreSecondaire, serie?.id) {
        getCoverImageFile(context, serie?.id, titrePrincipal.ifBlank { serie?.titre }, "serie")
    }
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .imePadding()
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = if (serie == null) "Ajouter une Série" else "Modifier la Série",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(90.dp, 120.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { imagePickerLauncher.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {
                            val displayModel = selectedImageUri ?: existingCoverFile
                            if (displayModel != null) {
                                AsyncImage(
                                    model = ImageRequest.Builder(context)
                                        .data(displayModel)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = "Image de couverture",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Charger",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Image",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            OutlinedButton(onClick = { imagePickerLauncher.launch("image/*") }) {
                                Text(if (selectedImageUri != null || (existingCoverFile != null && existingCoverFile.exists())) "Changer l'image" else "Charger une image")
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Format: titreprincipal - titre secondaire_serie",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = titrePrincipal,
                        onValueChange = { titrePrincipal = it },
                        label = { Text("Titre principal") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = titreSecondaire,
                        onValueChange = { titreSecondaire = it },
                        label = { Text("Titre secondaire") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Column(
                        modifier = Modifier.padding(horizontal = 2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Note",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Spacer(Modifier.weight(1f))

                            Text(
                                text = "%.2f / 20".format(note),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    note = (note - 0.25f).coerceAtLeast(0f)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = "Diminuer"
                                )
                            }

                            Slider(
                                modifier = Modifier.weight(1f),
                                value = note,
                                onValueChange = { note = it },
                                valueRange = 0f..20f,
                                steps = 79
                            )

                            IconButton(
                                onClick = {
                                    note = (note + 0.25f).coerceAtMost(20f)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Augmenter"
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NumberCounter(
                            label = "Épisodes vus",
                            value = nbEpVu,
                            onValueChange = { nbEpVu = it },
                            maxValue = nbEpTot,
                            modifier = Modifier.weight(1f)
                        )

                        NumberCounter(
                            label = "Épisodes total",
                            value = nbEpTot,
                            onValueChange = {
                                nbEpTot = it
                                nbEpVu = nbEpVu.coerceAtMost(it)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    Column {
                        Text("Statut mise à jour")

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("PAS SORTI", "EN COURS", "SORTI").forEach { status ->
                                OutlinedButton(
                                    onClick = { updated = status },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(
                                        horizontal = 4.dp,
                                        vertical = 4.dp
                                    ),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (updated == status)
                                            MaterialTheme.colorScheme.primaryContainer
                                        else
                                            Color.Transparent
                                    )
                                ) {
                                    Text(
                                        status,
                                        maxLines = 2,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    DropdownMenuField(
                        label = "Type",
                        selectedValue = type,
                        options = TYPE_OPTIONS,
                        onValueChange = { type = it }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    DropdownMenuField(
                        label = "Genre",
                        selectedValue = genre,
                        options = GENRE_OPTIONS,
                        onValueChange = { genre = it }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    DropdownMenuField(
                        label = "VO / Langue",
                        selectedValue = vo,
                        options = VO_OPTIONS,
                        onValueChange = { vo = it }
                    )


                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = studio,
                        onValueChange = { studio = it },
                        label = { Text("Studio") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = sortie,
                        onValueChange = { sortie = it },
                        label = { Text("Date de sortie") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    NumberCounter(
                        label = "Priorité",
                        value = priorite,
                        onValueChange = { priorite = it },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = notice,
                        onValueChange = { notice = it },
                        label = { Text("Notice") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismiss) {
                        Text("Annuler")
                    }
                    Spacer(modifier = Modifier.padding(start = 8.dp))
                    Button(
                        onClick = {
                            saveCoverImageForMedia(
                                context = context,
                                sourceUri = selectedImageUri,
                                existingCoverFile = existingCoverFile,
                                titrePrincipal = titrePrincipal,
                                titreSecondaire = titreSecondaire,
                                dataType = "serie"
                            )
                            val newSerie = Serie(
                                id = serie?.id,
                                titre = serie?.titre,
                                note = note.takeIf { it > 0f },
                                type = type.sanitizeString(),
                                genre = genre.sanitizeString(),
                                vo = vo.sanitizeString(),
                                updated = updated.sanitizeString(),
                                etat = null,
                                sortie = sortie,
                                nb_vu = serie?.nb_vu,
                                nb_ep_vu = nbEpVu,
                                nb_ep_res = null,
                                nb_ep_tot = nbEpTot,
                                priorite = priorite.takeIf { it > 0 },
                                notice = notice.sanitizeString(),
                                titre_principal = titrePrincipal.sanitizeString(),
                                titre_secondaire = titreSecondaire.sanitizeString(),
                                studio = studio.sanitizeString()
                            )
                            onSave(newSerie)
                        }
                    ) {
                        Text("Enregistrer")
                    }
                }
            }
        }
    }
}

@Composable
fun AddEditRomanDialog(
    roman: Roman? = null,
    onDismiss: () -> Unit,
    onSave: (Roman) -> Unit
) {
    var titrePrincipal by remember { mutableStateOf(roman?.titre_principal ?: "") }
    var titreSecondaire by remember { mutableStateOf(roman?.titre_secondaire ?: "") }
    var auteur by remember { mutableStateOf(roman?.auteur ?: "") }
    var note by remember { mutableFloatStateOf(roman?.note ?: 0f) }
    var type by remember { mutableStateOf(roman?.type ?: "") }
    var genre by remember { mutableStateOf(roman?.genre ?: "") }
    var nbEpVu by remember { mutableIntStateOf(roman?.nb_ep_vu ?: 0) }
    var nbEpTot by remember { mutableIntStateOf(roman?.nb_ep_tot ?: 0) }
    var updated by remember { mutableStateOf(roman?.updated ?: "") }
    var possede by remember { mutableStateOf(roman?.possede ?: "") }
    var notice by remember { mutableStateOf(roman?.notice ?: "") }

    val context = LocalContext.current
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    val existingCoverFile = remember(titrePrincipal, titreSecondaire, roman?.id) {
        getCoverImageFile(context, roman?.id, titrePrincipal.ifBlank { roman?.titre }, "roman")
    }
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .imePadding()
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = if (roman == null) "Ajouter un Roman" else "Modifier le Roman",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(90.dp, 120.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { imagePickerLauncher.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {
                            val displayModel = selectedImageUri ?: existingCoverFile
                            if (displayModel != null) {
                                AsyncImage(
                                    model = ImageRequest.Builder(context)
                                        .data(displayModel)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = "Image de couverture",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Charger",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Image",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            OutlinedButton(onClick = { imagePickerLauncher.launch("image/*") }) {
                                Text(if (selectedImageUri != null || (existingCoverFile != null && existingCoverFile.exists())) "Changer l'image" else "Charger une image")
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Format: titreprincipal - titre secondaire_roman",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = titrePrincipal,
                        onValueChange = { titrePrincipal = it },
                        label = { Text("Titre principal") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = titreSecondaire,
                        onValueChange = { titreSecondaire = it },
                        label = { Text("Titre secondaire") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = auteur,
                        onValueChange = { auteur = it },
                        label = { Text("Auteur") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Column(
                        modifier = Modifier.padding(horizontal = 2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Note",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Spacer(Modifier.weight(1f))

                            Text(
                                text = "%.2f / 20".format(note),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    note = (note - 0.25f).coerceAtLeast(0f)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = "Diminuer"
                                )
                            }

                            Slider(
                                modifier = Modifier.weight(1f),
                                value = note,
                                onValueChange = { note = it },
                                valueRange = 0f..20f,
                                steps = 79
                            )

                            IconButton(
                                onClick = {
                                    note = (note + 0.25f).coerceAtMost(20f)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Augmenter"
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NumberCounter(
                            label = "Épisodes vus",
                            value = nbEpVu,
                            onValueChange = { nbEpVu = it },
                            maxValue = nbEpTot,
                            modifier = Modifier.weight(1f)
                        )

                        NumberCounter(
                            label = "Épisodes total",
                            value = nbEpTot,
                            onValueChange = {
                                nbEpTot = it
                                nbEpVu = nbEpVu.coerceAtMost(it)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Column {
                        Text("Possédé")

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("OUI", "NON").forEach { option ->
                                OutlinedButton(
                                    onClick = { possede = option },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(
                                        horizontal = 4.dp,
                                        vertical = 4.dp
                                    ),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (possede == option)
                                            MaterialTheme.colorScheme.primaryContainer
                                        else
                                            Color.Transparent
                                    )
                                ) {
                                    Text(
                                        option,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Column {
                        Text("Statut mise à jour")

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("PAS SORTI", "EN COURS", "SORTI").forEach { status ->
                                OutlinedButton(
                                    onClick = { updated = status },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(
                                        horizontal = 4.dp,
                                        vertical = 4.dp
                                    ),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (updated == status)
                                            MaterialTheme.colorScheme.primaryContainer
                                        else
                                            Color.Transparent
                                    )
                                ) {
                                    Text(
                                        status,
                                        maxLines = 2,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    DropdownMenuField(
                        label = "Type",
                        selectedValue = type,
                        options = TYPE_OPTIONS,
                        onValueChange = { type = it }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    DropdownMenuField(
                        label = "Genre",
                        selectedValue = genre,
                        options = GENRE_OPTIONS,
                        onValueChange = { genre = it }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = notice,
                        onValueChange = { notice = it },
                        label = { Text("Notice") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismiss) {
                        Text("Annuler")
                    }
                    Spacer(modifier = Modifier.padding(start = 8.dp))
                    Button(
                        onClick = {
                            saveCoverImageForMedia(
                                context = context,
                                sourceUri = selectedImageUri,
                                existingCoverFile = existingCoverFile,
                                titrePrincipal = titrePrincipal,
                                titreSecondaire = titreSecondaire,
                                dataType = "roman"
                            )
                            val newRoman = Roman(
                                id = roman?.id,
                                titre = roman?.titre,
                                auteur = auteur.sanitizeString(),
                                note = note.takeIf { it > 0f },
                                type = type.sanitizeString(),
                                genre = genre.sanitizeString(),
                                updated = updated.sanitizeString(),
                                etat = null,
                                nb_vu = roman?.nb_vu,
                                nb_ep_vu = nbEpVu,
                                nb_ep_res = null,
                                nb_ep_tot = nbEpTot,
                                possede = possede.sanitizeString(),
                                notice = notice.sanitizeString(),
                                titre_principal = titrePrincipal.sanitizeString(),
                                titre_secondaire = titreSecondaire.sanitizeString()
                            )
                            onSave(newRoman)
                        }
                    ) {
                        Text("Enregistrer")
                    }
                }
            }
        }
    }
}

@Composable
fun AddEditWebtoonDialog(
    webtoon: Webtoon? = null,
    onDismiss: () -> Unit,
    onSave: (Webtoon) -> Unit
) {
    var titrePrincipal by remember { mutableStateOf(webtoon?.titre_principal ?: "") }
    var titreSecondaire by remember { mutableStateOf(webtoon?.titre_secondaire ?: "") }
    var auteur by remember { mutableStateOf(webtoon?.auteur ?: "") }
    var note by remember { mutableFloatStateOf(webtoon?.note ?: 0f) }
    var type by remember { mutableStateOf(webtoon?.type ?: "") }
    var genre by remember { mutableStateOf(webtoon?.genre ?: "") }
    var nbEpVu by remember { mutableIntStateOf(webtoon?.nb_ep_vu ?: 0) }
    var nbEpTot by remember { mutableIntStateOf(webtoon?.nb_ep_tot ?: 0) }
    var updated by remember { mutableStateOf(webtoon?.updated ?: "") }
    var notice by remember { mutableStateOf(webtoon?.notice ?: "") }

    val context = LocalContext.current
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    val existingCoverFile = remember(titrePrincipal, titreSecondaire, webtoon?.id) {
        getCoverImageFile(
            context,
            webtoon?.id,
            titrePrincipal.ifBlank { webtoon?.titre },
            "webtoon"
        )
    }
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .imePadding()
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = if (webtoon == null) "Ajouter un Webtoon" else "Modifier le Webtoon",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(90.dp, 120.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { imagePickerLauncher.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {
                            val displayModel = selectedImageUri ?: existingCoverFile
                            if (displayModel != null) {
                                AsyncImage(
                                    model = ImageRequest.Builder(context)
                                        .data(displayModel)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = "Image de couverture",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Charger",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Image",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            OutlinedButton(onClick = { imagePickerLauncher.launch("image/*") }) {
                                Text(if (selectedImageUri != null || (existingCoverFile != null && existingCoverFile.exists())) "Changer l'image" else "Charger une image")
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Format: titreprincipal - titre secondaire_webtoon",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = titrePrincipal,
                        onValueChange = { titrePrincipal = it },
                        label = { Text("Titre principal") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = titreSecondaire,
                        onValueChange = { titreSecondaire = it },
                        label = { Text("Titre secondaire") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = auteur,
                        onValueChange = { auteur = it },
                        label = { Text("Auteur") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Column(
                        modifier = Modifier.padding(horizontal = 2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Note",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Spacer(Modifier.weight(1f))

                            Text(
                                text = "%.2f / 20".format(note),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    note = (note - 0.25f).coerceAtLeast(0f)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = "Diminuer"
                                )
                            }

                            Slider(
                                modifier = Modifier.weight(1f),
                                value = note,
                                onValueChange = { note = it },
                                valueRange = 0f..20f,
                                steps = 79
                            )

                            IconButton(
                                onClick = {
                                    note = (note + 0.25f).coerceAtMost(20f)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Augmenter"
                                )
                            }
                        }
                    }


                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NumberCounter(
                            label = "Épisodes vus",
                            value = nbEpVu,
                            onValueChange = { nbEpVu = it },
                            maxValue = nbEpTot,
                            modifier = Modifier.weight(1f)
                        )

                        NumberCounter(
                            label = "Épisodes total",
                            value = nbEpTot,
                            onValueChange = {
                                nbEpTot = it
                                nbEpVu = nbEpVu.coerceAtMost(it)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Column {
                        Text("Statut mise à jour")

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("PAS SORTI", "EN COURS", "SORTI").forEach { status ->
                                OutlinedButton(
                                    onClick = { updated = status },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(
                                        horizontal = 4.dp,
                                        vertical = 4.dp
                                    ),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (updated == status)
                                            MaterialTheme.colorScheme.primaryContainer
                                        else
                                            Color.Transparent
                                    )
                                ) {
                                    Text(
                                        status,
                                        maxLines = 2,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    DropdownMenuField(
                        label = "Type",
                        selectedValue = type,
                        options = TYPE_OPTIONS,
                        onValueChange = { type = it }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    DropdownMenuField(
                        label = "Genre",
                        selectedValue = genre,
                        options = GENRE_OPTIONS,
                        onValueChange = { genre = it }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = notice,
                        onValueChange = { notice = it },
                        label = { Text("Notice") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismiss) {
                        Text("Annuler")
                    }
                    Spacer(modifier = Modifier.padding(start = 8.dp))
                    Button(
                        onClick = {
                            saveCoverImageForMedia(
                                context = context,
                                sourceUri = selectedImageUri,
                                existingCoverFile = existingCoverFile,
                                titrePrincipal = titrePrincipal,
                                titreSecondaire = titreSecondaire,
                                dataType = "webtoon"
                            )
                            val newWebtoon = Webtoon(
                                id = webtoon?.id,
                                titre = webtoon?.titre,
                                auteur = auteur.sanitizeString(),
                                note = note.takeIf { it > 0f },
                                type = type.sanitizeString(),
                                genre = genre.sanitizeString(),
                                updated = updated.sanitizeString(),
                                etat = null,
                                nb_vu = webtoon?.nb_vu,
                                nb_ep_vu = nbEpVu,
                                nb_ep_res = null,
                                nb_ep_tot = nbEpTot,
                                notice = notice.sanitizeString(),
                                titre_principal = titrePrincipal.sanitizeString(),
                                titre_secondaire = titreSecondaire.sanitizeString()
                            )
                            onSave(newWebtoon)
                        }
                    ) {
                        Text("Enregistrer")
                    }
                }
            }
        }
    }
}

@Composable
fun AddEditWattpadDialog(
    wattpad: Wattpad? = null,
    onDismiss: () -> Unit,
    onSave: (Wattpad) -> Unit
) {
    var titrePrincipal by remember { mutableStateOf(wattpad?.titre_principal ?: "") }
    var titreSecondaire by remember { mutableStateOf(wattpad?.titre_secondaire ?: "") }
    var auteur by remember { mutableStateOf(wattpad?.auteur ?: "") }
    var note by remember { mutableFloatStateOf(wattpad?.note ?: 0f) }
    var type by remember { mutableStateOf(wattpad?.type ?: "") }
    var genre by remember { mutableStateOf(wattpad?.genre ?: "") }
    var nbEpVu by remember { mutableIntStateOf(wattpad?.nb_ep_vu ?: 0) }
    var nbEpTot by remember { mutableIntStateOf(wattpad?.nb_ep_tot ?: 0) }
    var updated by remember { mutableStateOf(wattpad?.updated ?: "") }
    var notice by remember { mutableStateOf(wattpad?.notice ?: "") }

    val context = LocalContext.current
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    val existingCoverFile = remember(titrePrincipal, titreSecondaire, wattpad?.id) {
        getCoverImageFile(
            context,
            wattpad?.id,
            titrePrincipal.ifBlank { wattpad?.titre },
            "wattpad"
        )
    }
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .imePadding()
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = if (wattpad == null) "Ajouter sur Wattpad" else "Modifier sur Wattpad",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(90.dp, 120.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { imagePickerLauncher.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {
                            val displayModel = selectedImageUri ?: existingCoverFile
                            if (displayModel != null) {
                                AsyncImage(
                                    model = ImageRequest.Builder(context)
                                        .data(displayModel)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = "Image de couverture",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Charger",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Image",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            OutlinedButton(onClick = { imagePickerLauncher.launch("image/*") }) {
                                Text(if (selectedImageUri != null || (existingCoverFile != null && existingCoverFile.exists())) "Changer l'image" else "Charger une image")
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Format: titreprincipal - titre secondaire_wattpad",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = titrePrincipal,
                        onValueChange = { titrePrincipal = it },
                        label = { Text("Titre principal") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = titreSecondaire,
                        onValueChange = { titreSecondaire = it },
                        label = { Text("Titre secondaire") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = auteur,
                        onValueChange = { auteur = it },
                        label = { Text("Auteur") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Column(
                        modifier = Modifier.padding(horizontal = 2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Note",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Spacer(Modifier.weight(1f))

                            Text(
                                text = "%.2f / 20".format(note),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    note = (note - 0.25f).coerceAtLeast(0f)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = "Diminuer"
                                )
                            }

                            Slider(
                                modifier = Modifier.weight(1f),
                                value = note,
                                onValueChange = { note = it },
                                valueRange = 0f..20f,
                                steps = 79
                            )

                            IconButton(
                                onClick = {
                                    note = (note + 0.25f).coerceAtMost(20f)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Augmenter"
                                )
                            }
                        }
                    }


                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NumberCounter(
                            label = "Épisodes vus",
                            value = nbEpVu,
                            onValueChange = { nbEpVu = it },
                            maxValue = nbEpTot,
                            modifier = Modifier.weight(1f)
                        )

                        NumberCounter(
                            label = "Épisodes total",
                            value = nbEpTot,
                            onValueChange = {
                                nbEpTot = it
                                nbEpVu = nbEpVu.coerceAtMost(it)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Column {
                        Text("Statut mise à jour")

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("PAS SORTI", "EN COURS", "SORTI").forEach { status ->
                                OutlinedButton(
                                    onClick = { updated = status },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(
                                        horizontal = 4.dp,
                                        vertical = 4.dp
                                    ),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (updated == status)
                                            MaterialTheme.colorScheme.primaryContainer
                                        else
                                            Color.Transparent
                                    )
                                ) {
                                    Text(
                                        status,
                                        maxLines = 2,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    DropdownMenuField(
                        label = "Type",
                        selectedValue = type,
                        options = TYPE_OPTIONS,
                        onValueChange = { type = it }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    DropdownMenuField(
                        label = "Genre",
                        selectedValue = genre,
                        options = GENRE_OPTIONS,
                        onValueChange = { genre = it }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = notice,
                        onValueChange = { notice = it },
                        label = { Text("Notice") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismiss) {
                        Text("Annuler")
                    }
                    Spacer(modifier = Modifier.padding(start = 8.dp))
                    Button(
                        onClick = {
                            saveCoverImageForMedia(
                                context = context,
                                sourceUri = selectedImageUri,
                                existingCoverFile = existingCoverFile,
                                titrePrincipal = titrePrincipal,
                                titreSecondaire = titreSecondaire,
                                dataType = "wattpad"
                            )
                            val newWattpad = Wattpad(
                                id = wattpad?.id,
                                titre = wattpad?.titre,
                                auteur = auteur.sanitizeString(),
                                note = note.takeIf { it > 0f },
                                type = type.sanitizeString(),
                                genre = genre.sanitizeString(),
                                updated = updated.sanitizeString(),
                                etat = null,
                                nb_vu = wattpad?.nb_vu,
                                nb_ep_vu = nbEpVu,
                                nb_ep_res = null,
                                nb_ep_tot = nbEpTot,
                                notice = notice.sanitizeString(),
                                titre_principal = titrePrincipal.sanitizeString(),
                                titre_secondaire = titreSecondaire.sanitizeString()
                            )
                            onSave(newWattpad)
                        }
                    ) {
                        Text("Enregistrer")
                    }
                }
            }
        }
    }
}
