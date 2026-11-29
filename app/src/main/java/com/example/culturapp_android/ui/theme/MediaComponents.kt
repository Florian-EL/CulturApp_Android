package com.example.culturapp_android.ui.theme

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.provider.DocumentsContract
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.StarRate
import androidx.compose.material.icons.outlined.StarRate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.documentfile.provider.DocumentFile
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.culturapp_android.data.Film
import com.example.culturapp_android.data.Manga
import com.example.culturapp_android.data.Roman
import com.example.culturapp_android.data.Serie
import com.example.culturapp_android.data.Wattpad
import com.example.culturapp_android.data.Webtoon
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

fun getCoverImageFile(context: Context, id: Int?, titre: String?, dataType: String?): File? {
    val dbFile = context.getDatabasePath("library.db")
    val dbDir = dbFile.parentFile
    Log.d("CoverDebug", "dbFile: $dbFile, dbDir: $dbDir")
    if (dbDir == null || !dbDir.exists()) {
        Log.d("CoverDebug", "dbDir is null or does not exist for library.db")
        return null
    }

    val extensions = listOf("jpg", "jpeg", "png", "webp", "JPG", "JPEG", "PNG", "WEBP")
    val allFiles = dbDir.list()?.toList() ?: emptyList()
    Log.d(
        "CoverDebug",
        "In $dbDir Searching cover for id=$id, titre=$titre, dataType=$dataType in dir=${dbDir.absolutePath} (Files count: ${allFiles.size})"
    )

    if (id != null) {
        for (ext in extensions) {
            val file = File(dbDir, "$id.$ext")
            if (file.exists() && file.isFile) {
                Log.d("CoverDebug", "Found cover by ID: ${file.absolutePath}")
                return file
            }
        }
    }

    if (!titre.isNullOrBlank()) {
        val safeTitle = titre.replace(Regex(":"), "_")
        val allSupports = listOf("film", "serie", "roman", "manga", "webtoon", "wattpad")
        val supportsToTest = (listOfNotNull(dataType) + allSupports).distinct()

        for (type in supportsToTest) {
            val imageName = "${safeTitle}_${type}"
            for (ext in extensions) {
                val file = File(dbDir, "$imageName.$ext")
                if (file.exists() && file.isFile) {
                    Log.d(
                        "CoverDebug",
                        "Found cover by titre_dataType ($type): ${file.absolutePath}"
                    )
                    return file
                }
            }
        }

        Log.d("CoverDebug", "Trying exact titre: $titre")
        for (ext in extensions) {
            val file = File(dbDir, "$titre.$ext")
            if (file.exists() && file.isFile) {
                Log.d("CoverDebug", "Found cover by titre alone: ${file.absolutePath}")
                return file
            }
            val safeFile = File(dbDir, "$safeTitle.$ext")
            if (safeFile.exists() && safeFile.isFile) {
                Log.d("CoverDebug", "Found cover by safeTitle alone: ${safeFile.absolutePath}")
                return safeFile
            }
        }

        // Case-insensitive fallback check across files in dbDir
        val candidateNames = supportsToTest.map { "${safeTitle}_${it}" } + titre + safeTitle
        val matchedFile = dbDir.listFiles()?.find { f ->
            val nameNoExt = f.nameWithoutExtension
            val ext = f.extension
            extensions.contains(ext) && candidateNames.any { candidate ->
                nameNoExt.equals(candidate, ignoreCase = true)
            }
        }
        if (matchedFile != null) {
            Log.d(
                "CoverDebug",
                "Found cover by case-insensitive fallback: ${matchedFile.absolutePath}"
            )
            return matchedFile
        }
    }

    Log.d(
        "CoverDebug",
        "Cover NOT found for id=$id, titre=$titre, dataType=$dataType. Available files in dir: $allFiles"
    )
    return null
}

fun findCoverImageForOeuvre(
    context: Context,
    oeuvre: String?,
    films: List<Film> = emptyList(),
    series: List<Serie> = emptyList(),
    romans: List<Roman> = emptyList(),
    mangas: List<Manga> = emptyList(),
    webtoons: List<Webtoon> = emptyList(),
    wattpads: List<Wattpad> = emptyList()
): File? {
    if (oeuvre.isNullOrBlank()) return null

    // 1. Try direct search by title
    val directFile = getCoverImageFile(context, null, oeuvre, null)
    if (directFile != null && directFile.exists()) {
        return directFile
    }

    // 2. Search in media collections in support order: Film, Serie, Roman, Manga, Webtoon, Wattpad
    val cleanOeuvre = oeuvre.trim()

    fun matches(titrePrincipal: String?, titre: String?): Boolean {
        val tp = titrePrincipal?.trim()
        val t = titre?.trim()
        if (!tp.isNullOrEmpty()) {
            if (tp.equals(cleanOeuvre, ignoreCase = true)) return true
            if (cleanOeuvre.equals(tp, ignoreCase = true)) return true
            if (tp.startsWith(cleanOeuvre, ignoreCase = true)) return true
            if (cleanOeuvre.startsWith(tp, ignoreCase = true)) return true
        }
        if (!t.isNullOrEmpty()) {
            if (t.equals(cleanOeuvre, ignoreCase = true)) return true
            if (t.startsWith(cleanOeuvre, ignoreCase = true)) return true
        }
        return false
    }

    // Films
    for (item in films) {
        if (matches(item.titre_principal, item.titre)) {
            val file =
                getCoverImageFile(context, item.id, item.titre ?: item.titre_principal, "film")
            if (file != null && file.exists()) return file
        }
    }

    // Series
    for (item in series) {
        if (matches(item.titre_principal, item.titre)) {
            val file =
                getCoverImageFile(context, item.id, item.titre ?: item.titre_principal, "serie")
            if (file != null && file.exists()) return file
        }
    }

    // Romans
    for (item in romans) {
        if (matches(item.titre_principal, item.titre)) {
            val file =
                getCoverImageFile(context, item.id, item.titre ?: item.titre_principal, "roman")
            if (file != null && file.exists()) return file
        }
    }

    // Mangas
    for (item in mangas) {
        if (matches(item.titre_principal, item.titre)) {
            val file =
                getCoverImageFile(context, item.id, item.titre ?: item.titre_principal, "manga")
            if (file != null && file.exists()) return file
        }
    }

    // Webtoons
    for (item in webtoons) {
        if (matches(item.titre_principal, item.titre)) {
            val file =
                getCoverImageFile(context, item.id, item.titre ?: item.titre_principal, "webtoon")
            if (file != null && file.exists()) return file
        }
    }

    // Wattpads
    for (item in wattpads) {
        if (matches(item.titre_principal, item.titre)) {
            val file =
                getCoverImageFile(context, item.id, item.titre ?: item.titre_principal, "wattpad")
            if (file != null && file.exists()) return file
        }
    }

    return null
}

@Composable
fun StarRating(
    note: Float?,
    modifier: Modifier = Modifier
) {
    val rating5 = ((note ?: 0f) / 4f).coerceIn(0f, 5f)

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        for (i in 1..5) {
            val icon = if (rating5 >= i) {
                Icons.Filled.StarRate
            } else {
                Icons.Outlined.StarRate
            }


            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(12.dp)
            )
        }
    }
}

@Composable
fun MediaCard(
    title: String?,
    secondtitre: String?,
    note: Float?,
    nbEpVu: Int?,
    nbEpTot: Int?,
    coverFile: File?,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (coverFile != null && coverFile.exists()) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(coverFile)
                            .memoryCacheKey("${coverFile.absolutePath}_${coverFile.lastModified()}")
                            .diskCacheKey("${coverFile.absolutePath}_${coverFile.lastModified()}")
                            .crossfade(true)
                            .build(),
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Movie,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Column(
                modifier = Modifier.height(70.dp)
            ) {
                Text(
                    text = title ?: "",
                    fontSize = 10.sp,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.Medium
                )

                Text(
                    text = secondtitre ?: "",
                    fontSize = 9.sp,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }


            Spacer(modifier = Modifier.height(2.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (note != null && note > 0) {
                    Column {
                        StarRating(note = note)
                        Text(
                            text = "%.2f / 20".format(note),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(18.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (nbEpVu != null || nbEpTot != null) {
                    Text(
                        text = "Ép: ${nbEpVu ?: "-"} / ${nbEpTot ?: "-"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 9.sp
                    )
                }
            }
        }
    }
}

@Composable
fun DetailDialog(
    title: String,
    details: List<Pair<String, String?>>,
    coverFile: File?,
    onDismiss: () -> Unit,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    val context = LocalContext.current
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.95f)
                .padding(4.dp),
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
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Row {
                        IconButton(onClick = onDismiss) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Fermer")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                HorizontalDivider()

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            if (coverFile != null && coverFile.exists()) {
                                AsyncImage(
                                    model = ImageRequest.Builder(context)
                                        .data(coverFile)
                                        .memoryCacheKey("${coverFile.absolutePath}_${coverFile.lastModified()}")
                                        .diskCacheKey("${coverFile.absolutePath}_${coverFile.lastModified()}")
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = title,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Movie,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                        }
                    }

                    items(details.filter {
                        val valStr = (it.second ?: "").trim()
                        valStr.isNotEmpty() &&
                                !valStr.equals("None", ignoreCase = true) &&
                                !valStr.equals("null", ignoreCase = true) &&
                                valStr != "0/20" &&
                                !valStr.startsWith("0.00")
                    }) { (label, value) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = value ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1.5f)
                            )
                        }
                        HorizontalDivider(
                            modifier = Modifier.padding(top = 4.dp),
                            thickness = 0.5.dp
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    if (onDelete != null) {
                        androidx.compose.material3.TextButton(onClick = onDelete) {
                            Text("Supprimer", color = MaterialTheme.colorScheme.error)
                        }
                    }
                    if (onEdit != null) {
                        androidx.compose.material3.TextButton(onClick = onEdit) {
                            Text("Éditer")
                        }
                    }
                    androidx.compose.material3.TextButton(onClick = onDismiss) {
                        Text("Fermer")
                    }
                }

            }
        }
    }
}

@Composable
fun GroupedMediaCard(
    title: String?,
    itemsCount: Int,
    coverFiles: List<File?>,
    note: Float?,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val validCovers = coverFiles.filter { it != null && it.exists() }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (coverFiles.size >= 4 && validCovers.isNotEmpty()) {
                    val first4 = coverFiles.take(4)
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .padding(0.5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val file = first4.getOrNull(0)
                                if (file != null && file.exists()) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(context)
                                            .data(file)
                                            .memoryCacheKey("${file.absolutePath}_${file.lastModified()}")
                                            .diskCacheKey("${file.absolutePath}_${file.lastModified()}")
                                            .crossfade(true).build(),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .padding(0.5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val file = first4.getOrNull(1)
                                if (file != null && file.exists()) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(context)
                                            .data(file)
                                            .memoryCacheKey("${file.absolutePath}_${file.lastModified()}")
                                            .diskCacheKey("${file.absolutePath}_${file.lastModified()}")
                                            .crossfade(true).build(),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                        Row(modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .padding(0.5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val file = first4.getOrNull(2)
                                if (file != null && file.exists()) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(context)
                                            .data(file)
                                            .memoryCacheKey("${file.absolutePath}_${file.lastModified()}")
                                            .diskCacheKey("${file.absolutePath}_${file.lastModified()}")
                                            .crossfade(true).build(),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .padding(0.5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val file = first4.getOrNull(3)
                                if (file != null && file.exists()) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(context)
                                            .data(file)
                                            .memoryCacheKey("${file.absolutePath}_${file.lastModified()}")
                                            .diskCacheKey("${file.absolutePath}_${file.lastModified()}")
                                            .crossfade(true).build(),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }
                } else {
                    val firstFile = coverFiles.firstOrNull()
                    if (firstFile != null && firstFile.exists()) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(firstFile)
                                .memoryCacheKey("${firstFile.absolutePath}_${firstFile.lastModified()}")
                                .diskCacheKey("${firstFile.absolutePath}_${firstFile.lastModified()}")
                                .crossfade(true)
                                .build(),
                            contentDescription = title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Movie,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Column(
                modifier = Modifier.height(70.dp)
            ) {
                Text(
                    text = title ?: "",
                    fontSize = 10.sp,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.Medium,
                    maxLines = 3
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (note != null && note > 0) {
                    Column {
                        StarRating(note = note)
                        Text(
                            text = "%.2f / 20".format(note),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(18.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = "$itemsCount œuvre${if (itemsCount > 1) "s" else ""}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 9.sp
                )
            }
        }
    }
}

fun <T> getPrioritizedGroupList(list: List<T>): List<T> {
    return list.sortedWith(
        compareBy<T> { item ->
            val etat = when (item) {
                is Film -> item.etat
                is Serie -> item.etat
                is Roman -> item.etat
                is Manga -> item.etat
                is Webtoon -> item.etat
                is Wattpad -> item.etat
                else -> null
            }
            if (etat == "FINI") 1 else 0
        }.thenBy { item ->
            when (item) {
                is Film -> item.titre ?: ""
                is Serie -> item.titre ?: ""
                is Roman -> item.titre ?: ""
                is Manga -> item.titre ?: ""
                is Webtoon -> item.titre ?: ""
                is Wattpad -> item.titre ?: ""
                else -> ""
            }
        }
    )
}

fun shouldGroup(groupList: List<Any>): Boolean {
    if (groupList.size >= 4) return true
    if (groupList.size >= 2) {
        val hasEnCours = groupList.any { item ->
            val etat = when (item) {
                is Film -> item.etat
                is Serie -> item.etat
                is Roman -> item.etat
                is Manga -> item.etat
                is Webtoon -> item.etat
                is Wattpad -> item.etat
                else -> null
            }
            etat == "EN COURS"
        }
        val hasFini = groupList.any { item ->
            val updated = when (item) {
                is Film -> item.updated
                is Serie -> item.updated
                is Roman -> item.updated
                is Manga -> item.updated
                is Webtoon -> item.updated
                is Wattpad -> item.updated
                else -> null
            }
            updated == "EN COURS"
        }
        return hasEnCours or hasFini
    }
    return false
}

fun getPhysicalFileFromUri(context: Context, uri: Uri): File? {
    try {
        if (uri.authority == "com.android.externalstorage.documents") {
            val docId = if (DocumentsContract.isDocumentUri(context, uri)) {
                DocumentsContract.getDocumentId(uri)
            } else {
                DocumentsContract.getTreeDocumentId(uri)
            }
            if (!docId.isNullOrEmpty() && docId.contains(":")) {
                val split = docId.split(":")
                val type = split[0]
                val relativePath = if (split.size > 1) split[1] else ""

                val rootPath = if (type.equals("primary", ignoreCase = true)) {
                    Environment.getExternalStorageDirectory().absolutePath
                } else {
                    "/storage/$type"
                }

                val candidate = File(rootPath, relativePath)
                if (candidate.exists()) {
                    return candidate
                }
            }
        }
    } catch (e: Exception) {
        Log.w("MediaComponents", "Could not resolve physical file path from $uri", e)
    }
    return null
}

fun saveCoverImageForMedia(
    context: Context,
    sourceUri: Uri?,
    existingCoverFile: File?,
    titrePrincipal: String?,
    titreSecondaire: String?,
    dataType: String
) {
    val cleanPrincipal = (titrePrincipal ?: "").trim()
    val cleanSecondaire = (titreSecondaire ?: "").trim()
    if (cleanPrincipal.isEmpty()) return

    val baseName = if (cleanSecondaire.isNotEmpty()) {
        "$cleanPrincipal - $cleanSecondaire"
    } else {
        cleanPrincipal
    }
    val safeBaseName = baseName.replace(Regex("[:/\\\\]"), "_")

    val ext = if (sourceUri != null) {
        val mimeType = context.contentResolver.getType(sourceUri)
        when {
            mimeType?.contains("png", true) == true -> "png"
            mimeType?.contains("webp", true) == true -> "webp"
            else -> "jpg"
        }
    } else if (existingCoverFile != null && existingCoverFile.exists()) {
        existingCoverFile.extension.ifBlank { "jpg" }
    } else {
        "jpg"
    }

    val fileName = "${safeBaseName}_${dataType}.$ext"

    val dbFile = context.getDatabasePath("library.db")
    val dbDir = dbFile.parentFile ?: return
    dbDir.mkdirs()
    val internalFile = File(dbDir, fileName)

    if (sourceUri != null) {
        try {
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(internalFile).use { output ->
                    input.copyTo(output)
                    output.flush()
                    output.fd.sync()
                }
            }
            Log.i("ImageSave", "Saved new cover from uri to internal: ${internalFile.absolutePath}")
        } catch (e: Exception) {
            Log.e("ImageSave", "Error saving cover from uri", e)
        }
    } else if (existingCoverFile != null && existingCoverFile.exists()) {
        if (existingCoverFile.absolutePath != internalFile.absolutePath) {
            try {
                existingCoverFile.copyTo(internalFile, overwrite = true)
                Log.i(
                    "ImageSave",
                    "Copied existing cover to new name: ${internalFile.absolutePath}"
                )
            } catch (e: Exception) {
                Log.e("ImageSave", "Error copying existing cover", e)
            }
        }
    }

    val prefs = context.getSharedPreferences("culturapp_prefs", Context.MODE_PRIVATE)
    val savedUriStr = prefs.getString("saved_db_folder_uri", null)
    if (!savedUriStr.isNullOrBlank() && internalFile.exists()) {
        val folderUri = Uri.parse(savedUriStr)
        try {
            val takeFlags =
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(folderUri, takeFlags)
        } catch (e: Exception) {
            Log.w("ImageSave", "Could not take persistable URI permission", e)
        }

        val physicalDir = getPhysicalFileFromUri(context, folderUri)
        var externalSaved = false
        if (physicalDir != null && physicalDir.exists() && physicalDir.isDirectory) {
            val externalFile = File(physicalDir, fileName)
            try {
                FileInputStream(internalFile).use { input ->
                    FileOutputStream(externalFile).use { output ->
                        input.copyTo(output)
                        output.flush()
                        output.fd.sync()
                    }
                }
                externalSaved = true
                Log.i("ImageSave", "Saved cover to external physical: ${externalFile.absolutePath}")
            } catch (e: Exception) {
                Log.w("ImageSave", "Failed to save cover to external physical", e)
            }
        }

        if (!externalSaved) {
            try {
                val documentDir = DocumentFile.fromTreeUri(context, folderUri)
                if (documentDir != null) {
                    var targetDoc = documentDir.findFile(fileName)
                    if (targetDoc == null) {
                        targetDoc = documentDir.createFile("image/*", fileName)
                    }
                    targetDoc?.uri?.let { uri ->
                        context.contentResolver.openOutputStream(uri, "wt")?.use { output ->
                            FileInputStream(internalFile).use { input ->
                                input.copyTo(output)
                                output.flush()
                            }
                        }
                        Log.i("ImageSave", "Saved cover to external via SAF: $uri")
                    }
                }
            } catch (e: Exception) {
                Log.e("ImageSave", "Error saving cover to external via SAF", e)
            }
        }
    }
}



