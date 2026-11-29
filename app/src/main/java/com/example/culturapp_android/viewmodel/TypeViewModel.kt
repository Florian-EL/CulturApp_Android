package com.example.culturapp_android.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Environment
import android.provider.DocumentsContract
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.culturapp_android.data.AppDatabase
import com.example.culturapp_android.data.Citation
import com.example.culturapp_android.data.Film
import com.example.culturapp_android.data.LibraryRepository
import com.example.culturapp_android.data.Manga
import com.example.culturapp_android.data.Roman
import com.example.culturapp_android.data.Serie
import com.example.culturapp_android.data.Wattpad
import com.example.culturapp_android.data.Webtoon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

class TypeViewModel(
    application: Application,
) : AndroidViewModel(application) {

    private var database: AppDatabase =
        Room.databaseBuilder(
            application,
            AppDatabase::class.java,
            "library.db"
        )
            .setJournalMode(RoomDatabase.JournalMode.TRUNCATE)
            .fallbackToDestructiveMigration()
            .build()

    private var libraryRepository =
        LibraryRepository(
            database.filmdaos(),
            database.seriedaos(),
            database.romandaos(),
            database.mangadaos(),
            database.webtoondaos(),
            database.wattpaddaos(),
            database.citationdaos(),
        )

    private fun reopenLocalDatabase(context: Context) {
        try {
            database.close()
        } catch (e: Exception) {
            Log.w("TypeViewModel", "Error closing old database", e)
        }

        database = Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "library.db"
        )
            .setJournalMode(RoomDatabase.JournalMode.TRUNCATE)
            .fallbackToDestructiveMigration()
            .build()

        libraryRepository = LibraryRepository(
            database.filmdaos(),
            database.seriedaos(),
            database.romandaos(),
            database.mangadaos(),
            database.webtoondaos(),
            database.wattpaddaos(),
            database.citationdaos(),
        )
    }

    var film by mutableStateOf<List<Film>>(emptyList())
        private set

    var serie by mutableStateOf<List<Serie>>(emptyList())
        private set

    var romans by mutableStateOf<List<Roman>>(emptyList())
        private set

    var mangas by mutableStateOf<List<Manga>>(emptyList())
        private set

    var webtoon by mutableStateOf<List<Webtoon>>(emptyList())
        private set

    var wattpad by mutableStateOf<List<Wattpad>>(emptyList())
        private set

    var citations by mutableStateOf<List<Citation>>(emptyList())
        private set

    var statusMessage by mutableStateOf<String?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isImagesLoading by mutableStateOf(false)
        private set

    var imagesVersion by mutableIntStateOf(0)
        private set

    var isFirstLaunchCompleted by mutableStateOf(false)
        private set

    var selectedCategories by mutableStateOf<Set<String>>(
        setOf(
            "FILM",
            "SERIE",
            "ROMAN",
            "MANGA",
            "WEBTOON",
            "WATTPAD"
        )
    )
        private set

    private var copyImagesJob: kotlinx.coroutines.Job? = null

    fun getExistingTables(): List<String> {
        val tables = mutableListOf<String>()
        try {
            val cursor =
                database.openHelper.readableDatabase.query("SELECT name FROM sqlite_master WHERE type='table'")
            while (cursor.moveToNext()) {
                val name = cursor.getString(0)
                if (!name.startsWith("android_") && !name.startsWith("sqlite_") && !name.startsWith(
                        "room_"
                    )
                ) {
                    tables.add(name)
                }
            }
            cursor.close()
        } catch (e: Exception) {
            Log.e("TypeViewModel", "Error checking existing tables", e)
        }
        return tables
    }

    init {
        val app = getApplication<Application>()
        val prefs = app.getSharedPreferences("culturapp_prefs", Context.MODE_PRIVATE)
        isFirstLaunchCompleted = prefs.getBoolean("is_first_launch_completed", false)
        val catStr =
            prefs.getString("selected_categories", "FILM,SERIE,ROMAN,MANGA,WEBTOON,WATTPAD")
        selectedCategories = catStr?.split(",")?.filter { it.isNotBlank() }?.toSet() ?: setOf(
            "FILM",
            "SERIE",
            "ROMAN",
            "MANGA",
            "WEBTOON",
            "WATTPAD"
        )

        if (isFirstLaunchCompleted) {
            val tables = getExistingTables()
            val savedUriStr = prefs.getString("saved_db_folder_uri", null)
            val hasUserTables = tables.any {
                it.lowercase() in listOf(
                    "film",
                    "serie",
                    "roman",
                    "manga",
                    "webtoon",
                    "wattpad",
                    "citation"
                )
            }
            if (!hasUserTables && savedUriStr.isNullOrEmpty()) {
                isFirstLaunchCompleted = false
                prefs.edit().putBoolean("is_first_launch_completed", false).apply()
            }
        }

        viewModelScope.launch {
            fetchAllLocalData()
        }
    }

    fun completeSetup(categories: Set<String>, storageUri: Uri?, keepExisting: Boolean) {
        val app = getApplication<Application>()
        val prefs = app.getSharedPreferences("culturapp_prefs", Context.MODE_PRIVATE)
        prefs.edit().apply {
            putBoolean("is_first_launch_completed", true)
            putString("selected_categories", categories.joinToString(","))
            if (storageUri != null) {
                putString("saved_db_folder_uri", storageUri.toString())
            } else {
                remove("saved_db_folder_uri")
            }
            apply()
        }

        if (!keepExisting) {
            try {
                database.close()
            } catch (e: Exception) {
            }
            app.deleteDatabase("library.db")
            reopenLocalDatabase(app)
        }

        selectedCategories = categories
        isFirstLaunchCompleted = true
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            isLoading = true
            try {
                val context = getApplication<Application>()
                val prefs = context.getSharedPreferences("culturapp_prefs", Context.MODE_PRIVATE)
                val savedUriStr = prefs.getString("saved_db_folder_uri", null)

                if (!savedUriStr.isNullOrEmpty()) {
                    try {
                        loadDatabaseFromFolderInternal(Uri.parse(savedUriStr))
                    } catch (e: Exception) {
                        Log.e("TypeViewModel", "Error loading database from saved folder", e)
                        fetchAllLocalData()
                    }
                } else {
                    fetchAllLocalData()
                }
            } finally {
                isLoading = false
            }
        }
    }

    private suspend fun fetchAllLocalData() {
        try {
            val f = withContext(Dispatchers.IO) { libraryRepository.getFilm() }
            val s = withContext(Dispatchers.IO) { libraryRepository.getSerie() }
            val r = withContext(Dispatchers.IO) { libraryRepository.getRoman() }
            val m = withContext(Dispatchers.IO) { libraryRepository.getManga() }
            val w = withContext(Dispatchers.IO) { libraryRepository.getWebtoon() }
            val wt = withContext(Dispatchers.IO) { libraryRepository.getWattpad() }
            val c = withContext(Dispatchers.IO) { libraryRepository.getCitation() }

            withContext(Dispatchers.Main) {
                film = f
                serie = s
                romans = r
                mangas = m
                webtoon = w
                wattpad = wt
                citations = c
                imagesVersion++
            }
            Log.i(
                "TypeViewModel",
                "Data loaded: Films=${f.size}, Series=${s.size}, Romans=${r.size}, Mangas=${m.size}, Webtoon=${w.size}, Wattpad=${wt.size}, Citations=${c.size}"
            )
        } catch (e: Exception) {
            Log.e("TypeViewModel", "Error loading data from repository", e)
            withContext(Dispatchers.Main) {
                setStatus("Erreur de lecture de la base : ${e.message}", true)
            }
        }
    }

    private fun setStatus(message: String, isError: Boolean = false) {
        statusMessage = message
        if (isError) {
            Log.e("TypeViewModel", message)
        } else {
            Log.i("TypeViewModel", message)
        }
    }

    fun loadFilm() {
        viewModelScope.launch {
            try {
                film = withContext(Dispatchers.IO) { libraryRepository.getFilm() }
            } catch (e: Exception) {
                film = emptyList()
                setStatus(e.toString(), true)
            }
        }
    }

    fun loadSerie() {
        viewModelScope.launch {
            try {
                serie = withContext(Dispatchers.IO) { libraryRepository.getSerie() }
            } catch (e: Exception) {
                serie = emptyList()
                setStatus(e.toString(), true)
            }
        }
    }

    fun loadRoman() {
        viewModelScope.launch {
            try {
                romans = withContext(Dispatchers.IO) { libraryRepository.getRoman() }
            } catch (e: Exception) {
                romans = emptyList()
                setStatus(e.toString(), true)
            }
        }
    }

    fun loadManga() {
        viewModelScope.launch {
            try {
                mangas = withContext(Dispatchers.IO) { libraryRepository.getManga() }
            } catch (e: Exception) {
                mangas = emptyList()
                setStatus(e.toString(), true)
            }
        }
    }

    fun loadWebtoon() {
        viewModelScope.launch {
            try {
                webtoon = withContext(Dispatchers.IO) { libraryRepository.getWebtoon() }
            } catch (e: Exception) {
                webtoon = emptyList()
                setStatus(e.toString(), true)
            }
        }
    }

    fun loadWattpad() {
        viewModelScope.launch {
            try {
                wattpad = withContext(Dispatchers.IO) { libraryRepository.getWattpad() }
            } catch (e: Exception) {
                wattpad = emptyList()
                setStatus(e.toString(), true)
            }
        }
    }

    fun loadCitation() {
        viewModelScope.launch {
            try {
                citations = withContext(Dispatchers.IO) { libraryRepository.getCitation() }
            } catch (e: Exception) {
                citations = emptyList()
                setStatus(e.toString(), true)
            }
        }
    }

    suspend fun exportDatabaseToSavedFolder() = withContext(Dispatchers.IO) {
        val context = getApplication<Application>()
        val localDbFile = context.getDatabasePath("library.db")
        if (!localDbFile.exists()) return@withContext

        val prefs = context.getSharedPreferences("culturapp_prefs", Context.MODE_PRIVATE)
        val savedUriStr = prefs.getString("saved_db_folder_uri", null) ?: return@withContext
        val folderUri = Uri.parse(savedUriStr)

        try {
            val takeFlags =
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(folderUri, takeFlags)
        } catch (e: Exception) {
            Log.w("TypeViewModel", "Could not refresh persistable URI permission for export", e)
        }

        try {
            database.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(FULL)").close()
        } catch (e: Exception) {
            Log.w("TypeViewModel", "Checkpoint PRAGMA failed", e)
        }

        val physicalDir = getPhysicalFileFromUri(context, folderUri)
        var physicalDbFile: File? = null
        if (physicalDir != null && physicalDir.exists() && physicalDir.isDirectory) {
            physicalDbFile = physicalDir.listFiles()?.find { file ->
                val name = file.name ?: ""
                name.endsWith(".db", ignoreCase = true) || name.endsWith(
                    ".sqlite",
                    ignoreCase = true
                )
            }
            if (physicalDbFile == null) {
                physicalDbFile = File(physicalDir, "library.db")
            }
        }

        var copied = false
        if (physicalDbFile != null && (physicalDbFile.exists() || physicalDbFile.createNewFile())) {
            if (physicalDbFile.canWrite()) {
                try {
                    FileInputStream(localDbFile).use { input ->
                        FileOutputStream(physicalDbFile).use { output ->
                            input.copyTo(output)
                            output.flush()
                            output.fd.sync()
                        }
                    }
                    copied = true
                    Log.i(
                        "TypeViewModel",
                        "Exported database directly to physical file: ${physicalDbFile.absolutePath}"
                    )
                } catch (e: Exception) {
                    Log.w("TypeViewModel", "Direct physical export failed, falling back to SAF", e)
                }
            }
        }

        if (!copied) {
            val documentDir = DocumentFile.fromTreeUri(context, folderUri) ?: return@withContext
            var targetDoc = documentDir.listFiles()?.find { file ->
                val name = file.name ?: ""
                name.endsWith(".db", ignoreCase = true) || name.endsWith(
                    ".sqlite",
                    ignoreCase = true
                )
            }
            if (targetDoc == null) {
                targetDoc = documentDir.createFile("application/octet-stream", "library.db")
            }

            targetDoc?.uri?.let { uri ->
                context.contentResolver.openOutputStream(uri, "wt")?.use { output ->
                    FileInputStream(localDbFile).use { input ->
                        input.copyTo(output)
                        output.flush()
                    }
                    copied = true
                    Log.i("TypeViewModel", "Exported database via SAF to $uri")
                }
            }
        }
    }

    fun saveFilm(film: Film) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                libraryRepository.saveFilm(film)
                exportDatabaseToSavedFolder()
                fetchAllLocalData()
            } catch (e: Exception) {
                Log.e("TypeViewModel", "Error saving film", e)
                withContext(Dispatchers.Main) {
                    setStatus("Erreur lors de l'enregistrement du film : ${e.message}", true)
                }
            }
        }
    }

    fun deleteFilm(film: Film) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                libraryRepository.deleteFilm(film)
                exportDatabaseToSavedFolder()
                loadFilm()
            } catch (e: Exception) {
                Log.e("TypeViewModel", "Error deleting film", e)
                withContext(Dispatchers.Main) {
                    setStatus("Erreur lors de la suppression : ${e.message}", true)
                }
            }
        }
    }

    fun saveCitation(citation: Citation) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                libraryRepository.saveCitation(citation)
                exportDatabaseToSavedFolder()
                loadCitation()
            } catch (e: Exception) {
                Log.e("TypeViewModel", "Error saving citation", e)
                withContext(Dispatchers.Main) {
                    setStatus("Erreur lors de l'enregistrement de la citation : ${e.message}", true)
                }
            }
        }
    }

    fun deleteCitation(citation: Citation) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                libraryRepository.deleteCitation(citation)
                exportDatabaseToSavedFolder()
                loadCitation()
            } catch (e: Exception) {
                Log.e("TypeViewModel", "Error deleting citation", e)
                withContext(Dispatchers.Main) {
                    setStatus("Erreur lors de la suppression : ${e.message}", true)
                }
            }
        }
    }

    fun saveSerie(serie: Serie) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                libraryRepository.saveSerie(serie)
                exportDatabaseToSavedFolder()
                fetchAllLocalData()
            } catch (e: Exception) {
                Log.e("TypeViewModel", "Error saving serie", e)
                withContext(Dispatchers.Main) {
                    setStatus("Erreur lors de l'enregistrement de la série : ${e.message}", true)
                }
            }
        }
    }

    fun deleteSerie(serie: Serie) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                libraryRepository.deleteSerie(serie)
                exportDatabaseToSavedFolder()
                loadSerie()
            } catch (e: Exception) {
                Log.e("TypeViewModel", "Error deleting serie", e)
                withContext(Dispatchers.Main) {
                    setStatus("Erreur lors de la suppression : ${e.message}", true)
                }
            }
        }
    }

    fun saveRoman(roman: Roman) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                libraryRepository.saveRoman(roman)
                exportDatabaseToSavedFolder()
                fetchAllLocalData()
            } catch (e: Exception) {
                Log.e("TypeViewModel", "Error saving roman", e)
                withContext(Dispatchers.Main) {
                    setStatus("Erreur lors de l'enregistrement du roman : ${e.message}", true)
                }
            }
        }
    }

    fun deleteRoman(roman: Roman) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                libraryRepository.deleteRoman(roman)
                exportDatabaseToSavedFolder()
                loadRoman()
            } catch (e: Exception) {
                Log.e("TypeViewModel", "Error deleting roman", e)
                withContext(Dispatchers.Main) {
                    setStatus("Erreur lors de la suppression : ${e.message}", true)
                }
            }
        }
    }

    fun saveManga(manga: Manga) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                libraryRepository.saveManga(manga)
                exportDatabaseToSavedFolder()
                fetchAllLocalData()
            } catch (e: Exception) {
                Log.e("TypeViewModel", "Error saving manga", e)
                withContext(Dispatchers.Main) {
                    setStatus("Erreur lors de l'enregistrement du manga : ${e.message}", true)
                }
            }
        }
    }

    fun deleteManga(manga: Manga) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                libraryRepository.deleteManga(manga)
                exportDatabaseToSavedFolder()
                loadManga()
            } catch (e: Exception) {
                Log.e("TypeViewModel", "Error deleting manga", e)
                withContext(Dispatchers.Main) {
                    setStatus("Erreur lors de la suppression : ${e.message}", true)
                }
            }
        }
    }

    fun saveWebtoon(webtoon: Webtoon) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                libraryRepository.saveWebtoon(webtoon)
                exportDatabaseToSavedFolder()
                fetchAllLocalData()
            } catch (e: Exception) {
                Log.e("TypeViewModel", "Error saving webtoon", e)
                withContext(Dispatchers.Main) {
                    setStatus("Erreur lors de l'enregistrement du webtoon : ${e.message}", true)
                }
            }
        }
    }

    fun deleteWebtoon(webtoon: Webtoon) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                libraryRepository.deleteWebtoon(webtoon)
                exportDatabaseToSavedFolder()
                loadWebtoon()
            } catch (e: Exception) {
                Log.e("TypeViewModel", "Error deleting webtoon", e)
                withContext(Dispatchers.Main) {
                    setStatus("Erreur lors de la suppression : ${e.message}", true)
                }
            }
        }
    }

    fun saveWattpad(wattpad: Wattpad) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                libraryRepository.saveWattpad(wattpad)
                exportDatabaseToSavedFolder()
                fetchAllLocalData()
            } catch (e: Exception) {
                Log.e("TypeViewModel", "Error saving wattpad", e)
                withContext(Dispatchers.Main) {
                    setStatus("Erreur lors de l'enregistrement : ${e.message}", true)
                }
            }
        }
    }

    fun deleteWattpad(wattpad: Wattpad) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                libraryRepository.deleteWattpad(wattpad)
                exportDatabaseToSavedFolder()
                loadWattpad()
            } catch (e: Exception) {
                Log.e("TypeViewModel", "Error deleting wattpad", e)
                withContext(Dispatchers.Main) {
                    setStatus("Erreur lors de la suppression : ${e.message}", true)
                }
            }
        }
    }

    private fun getPhysicalFileFromUri(context: Context, uri: Uri): File? {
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
            Log.w("TypeViewModel", "Could not resolve physical file path from $uri", e)
        }
        return null
    }

    private fun copyUriToFile(context: Context, uri: Uri, destFile: File) {
        var copied = false
        try {
            context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                FileInputStream(pfd.fileDescriptor).use { input ->
                    FileOutputStream(destFile).use { output ->
                        input.copyTo(output)
                        output.flush()
                        output.fd.sync()
                    }
                }
                copied = true
            }
        } catch (e: Exception) {
            Log.w(
                "TypeViewModel",
                "openFileDescriptor failed for $uri, falling back to openInputStream",
                e
            )
        }

        if (!copied) {
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                    output.flush()
                    output.fd.sync()
                }
            } ?: throw IllegalStateException("Impossible d'ouvrir le flux pour $uri")
        }
    }

    private suspend fun scanAndCopyFile(context: Context, uri: Uri, destFile: File) =
        withContext(Dispatchers.IO) {
            val physicalFile = getPhysicalFileFromUri(context, uri)
            var copied = false

            if (physicalFile != null && physicalFile.exists()) {
                try {
                    MediaScannerConnection.scanFile(
                        context,
                        arrayOf(physicalFile.absolutePath),
                        null,
                        null
                    )
                } catch (e: Exception) {
                    Log.w(
                        "TypeViewModel",
                        "MediaScanner failed for ${physicalFile.absolutePath}",
                        e
                    )
                }

                try {
                    if (physicalFile.canRead()) {
                        FileInputStream(physicalFile).use { input ->
                            FileOutputStream(destFile).use { output ->
                                input.copyTo(output)
                                output.flush()
                                output.fd.sync()
                            }
                        }
                        copied = true
                        Log.i(
                            "TypeViewModel",
                            "Direct physical copy successful: ${physicalFile.absolutePath} -> ${destFile.absolutePath} (${destFile.length()} bytes)"
                        )
                    }
                } catch (e: Exception) {
                    Log.w("TypeViewModel", "Direct physical copy failed, falling back to SAF", e)
                }
            }

            if (!copied) {
                copyUriToFile(context, uri, destFile)
            }
        }

    fun updateSelectedCategories(categories: Set<String>) {
        val app = getApplication<Application>()
        val prefs = app.getSharedPreferences("culturapp_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("selected_categories", categories.joinToString(",")).apply()
        selectedCategories = categories
    }

    fun loadDatabaseFromFolder(folderUri: Uri) {
        viewModelScope.launch {
            isLoading = true
            try {
                loadDatabaseFromFolderInternal(folderUri)
            } catch (e: Exception) {
                Log.e("TypeViewModel", "Failed to load database from folder", e)
                withContext(Dispatchers.Main) {
                    setStatus("Erreur lors du chargement du dossier : ${e.message}", true)
                }
            } finally {
                isLoading = false
            }
        }
    }

    fun migrateDatabaseToFolder(folderUri: Uri) {
        viewModelScope.launch {
            isLoading = true
            try {
                migrateDatabaseToFolderInternal(folderUri)
            } catch (e: Exception) {
                Log.e("TypeViewModel", "Failed to migrate database to folder", e)
                withContext(Dispatchers.Main) {
                    setStatus("Erreur lors de la migration : ${e.message}", true)
                }
            } finally {
                isLoading = false
            }
        }
    }

    private suspend fun migrateDatabaseToFolderInternal(folderUri: Uri) =
        withContext(Dispatchers.IO) {
            val context = getApplication<Application>()
            try {
                val takeFlags =
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                context.contentResolver.takePersistableUriPermission(folderUri, takeFlags)
            } catch (e: Exception) {
                Log.w(
                    "TypeViewModel",
                    "Could not refresh persistable URI permission for migration",
                    e
                )
            }

            val physicalDir = getPhysicalFileFromUri(context, folderUri)
            val physicalDbFile =
                if (physicalDir != null && physicalDir.exists() && physicalDir.isDirectory) {
                    physicalDir.listFiles()?.find { file ->
                        val name = file.name ?: ""
                        name.endsWith(".db", ignoreCase = true) || name.endsWith(
                            ".sqlite",
                            ignoreCase = true
                        )
                    }
                } else {
                    null
                }

            val documentDir = DocumentFile.fromTreeUri(context, folderUri)
            val documentDbFile = documentDir?.listFiles()?.find { file ->
                val name = file.name ?: ""
                name.endsWith(".db", ignoreCase = true) || name.endsWith(
                    ".sqlite",
                    ignoreCase = true
                )
            }

            if (physicalDbFile != null || documentDbFile != null) {
                loadDatabaseFromFolderInternal(folderUri)
                withContext(Dispatchers.Main) {
                    setStatus("Base de données chargée depuis le dossier sélectionné")
                }
            } else {
                val prefs = context.getSharedPreferences("culturapp_prefs", Context.MODE_PRIVATE)
                prefs.edit().putString("saved_db_folder_uri", folderUri.toString()).apply()

                exportDatabaseToSavedFolder()

                val localDbFile = context.getDatabasePath("library.db")
                val dbParent = localDbFile.parentFile
                if (dbParent != null && dbParent.exists()) {
                    val localCovers = dbParent.listFiles()
                        ?.filter { it.isFile && it.name.isSupportedCoverImage() }.orEmpty()
                    if (localCovers.isNotEmpty()) {
                        if (physicalDir != null && physicalDir.exists() && physicalDir.isDirectory) {
                            localCovers.forEach { cover ->
                                try {
                                    val dest = File(physicalDir, cover.name)
                                    FileInputStream(cover).use { input ->
                                        FileOutputStream(dest).use { output ->
                                            input.copyTo(output)
                                            output.flush()
                                            output.fd.sync()
                                        }
                                    }
                                } catch (e: Exception) {
                                    Log.w(
                                        "TypeViewModel",
                                        "Error copying cover ${cover.name} to target folder",
                                        e
                                    )
                                }
                            }
                        } else if (documentDir != null) {
                            localCovers.forEach { cover ->
                                try {
                                    var doc = documentDir.findFile(cover.name)
                                    if (doc == null) {
                                        doc = documentDir.createFile("image/*", cover.name)
                                    }
                                    doc?.uri?.let { destUri ->
                                        context.contentResolver.openOutputStream(destUri)
                                            ?.use { output ->
                                                FileInputStream(cover).use { input ->
                                                    input.copyTo(output)
                                                    output.flush()
                                                }
                                            }
                                    }
                                } catch (e: Exception) {
                                    Log.w(
                                        "TypeViewModel",
                                        "Error copying cover ${cover.name} via SAF",
                                        e
                                    )
                                }
                            }
                        }
                    }
                }

                withContext(Dispatchers.Main) {
                    setStatus("Données migrées avec succès vers le nouveau dossier")
                }
            }
        }

    fun resetConfigOnly() {
        val app = getApplication<Application>()
        val prefs = app.getSharedPreferences("culturapp_prefs", Context.MODE_PRIVATE)
        prefs.edit().apply {
            remove("saved_db_folder_uri")
            putString("selected_categories", "FILM,SERIE,ROMAN,MANGA,WEBTOON,WATTPAD")
            putBoolean("is_first_launch_completed", false)
            apply()
        }
        selectedCategories = setOf("FILM", "SERIE", "ROMAN", "MANGA", "WEBTOON", "WATTPAD")
        isFirstLaunchCompleted = false
        setStatus("Configuration réinitialisée")
    }

    fun resetDataAndConfig() {
        viewModelScope.launch(Dispatchers.IO) {
            val app = getApplication<Application>()
            try {
                database.close()
            } catch (e: Exception) {
                Log.w("TypeViewModel", "Error closing database for reset", e)
            }
            app.deleteDatabase("library.db")

            val localDbFile = app.getDatabasePath("library.db")
            localDbFile.parentFile?.listFiles()?.forEach { file ->
                if (file.name.isSupportedCoverImage()) {
                    file.delete()
                }
            }

            val prefs = app.getSharedPreferences("culturapp_prefs", Context.MODE_PRIVATE)
            prefs.edit().clear().apply()

            withContext(Dispatchers.Main) {
                reopenLocalDatabase(app)
                selectedCategories = setOf("FILM", "SERIE", "ROMAN", "MANGA", "WEBTOON", "WATTPAD")
                isFirstLaunchCompleted = false
                film = emptyList()
                serie = emptyList()
                romans = emptyList()
                mangas = emptyList()
                webtoon = emptyList()
                wattpad = emptyList()
                citations = emptyList()
                setStatus("Réinitialisation complète effectuée")
            }
        }
    }


    private fun startBackgroundImagesCopy(context: Context, folderUri: Uri, physicalDir: File?) {
        copyImagesJob?.cancel()
        copyImagesJob = viewModelScope.launch(Dispatchers.IO) {
            val destFile = context.getDatabasePath("library.db")
            val parentDir = destFile.parentFile ?: return@launch
            withContext(Dispatchers.Main) {
                isImagesLoading = true
            }
            try {
                copyImages(context, folderUri, parentDir, physicalDir)
            } catch (e: Exception) {
                Log.e("TypeViewModel", "Error copying images in background", e)
            } finally {
                withContext(Dispatchers.Main) {
                    isImagesLoading = false
                    imagesVersion++
                }
            }
        }
    }

    private suspend fun copyImages(
        context: Context,
        folderUri: Uri,
        destDir: File,
        physicalDir: File?
    ) = withContext(Dispatchers.IO) {
        destDir.mkdirs()

        var copiedCount = 0
        var directCopyComplete = false
        if (physicalDir != null && physicalDir.exists() && physicalDir.isDirectory) {
            val imageFiles = physicalDir.listFiles()
                ?.filter { it.isFile && it.name.isSupportedCoverImage() }
                .orEmpty()

            if (imageFiles.isNotEmpty()) {
                var allSucceeded = true
                imageFiles.forEach { file ->
                    val imageDest = File(destDir, file.name)
                    val srcLength = file.length()
                    val srcLastModified = file.lastModified()
                    val shouldCopy = !imageDest.exists() ||
                            imageDest.length() == 0L ||
                            imageDest.length() != srcLength ||
                            (srcLastModified > 0 && srcLastModified > imageDest.lastModified())

                    if (shouldCopy) {
                        try {
                            FileInputStream(file).use { input ->
                                FileOutputStream(imageDest).use { output ->
                                    input.copyTo(output)
                                    output.flush()
                                    output.fd.sync()
                                }
                            }
                            if (srcLastModified > 0) {
                                imageDest.setLastModified(srcLastModified)
                            }
                            copiedCount++
                            if (copiedCount % 10 == 0) {
                                withContext(Dispatchers.Main) {
                                    imagesVersion++
                                }
                            }
                            Log.i(
                                "TypeViewModel",
                                "Copied updated cover ${file.name} to ${imageDest.absolutePath}"
                            )
                        } catch (e: Exception) {
                            allSucceeded = false
                            imageDest.delete()
                            Log.w(
                                "TypeViewModel",
                                "Direct copy failed for cover ${file.absolutePath}; will try SAF",
                                e
                            )
                        }
                    }
                }
                if (allSucceeded) {
                    directCopyComplete = true
                }
            }
        }

        // SAF fallback when direct physical access is not available or incomplete
        if (!directCopyComplete) {
            val documentDir = DocumentFile.fromTreeUri(context, folderUri)
            val imageFiles = documentDir?.listFiles()
                ?.filter { it.isFile && it.name?.isSupportedCoverImage() == true }
                .orEmpty()

            imageFiles.forEach { file ->
                val name = file.name ?: return@forEach
                val imageDest = File(destDir, name)
                val srcLength = file.length()
                val srcLastModified = file.lastModified()
                val shouldCopy = !imageDest.exists() ||
                        imageDest.length() == 0L ||
                        imageDest.length() != srcLength ||
                        (srcLastModified > 0 && srcLastModified > imageDest.lastModified())

                if (shouldCopy) {
                    try {
                        scanAndCopyFile(context, file.uri, imageDest)
                        if (srcLastModified > 0) {
                            imageDest.setLastModified(srcLastModified)
                        }
                        copiedCount++
                        if (copiedCount % 10 == 0) {
                            withContext(Dispatchers.Main) {
                                imagesVersion++
                            }
                        }
                        Log.i(
                            "TypeViewModel",
                            "Copied updated SAF cover $name to ${imageDest.absolutePath}"
                        )
                    } catch (e: Exception) {
                        imageDest.delete()
                        Log.w("TypeViewModel", "Failed to copy SAF image $name", e)
                    }
                }
            }
            if (documentDir == null) {
                Log.w("TypeViewModel", "Could not open selected folder through SAF: $folderUri")
            }
        }
    }

    private fun String.isSupportedCoverImage(): Boolean =
        endsWith(".jpg", ignoreCase = true) ||
                endsWith(".jpeg", ignoreCase = true) ||
                endsWith(".png", ignoreCase = true) ||
                endsWith(".webp", ignoreCase = true)

    private suspend fun loadDatabaseFromFolderInternal(folderUri: Uri) =
        withContext(Dispatchers.IO) {
            val context = getApplication<Application>()

            try {
                val takeFlags =
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                context.contentResolver.takePersistableUriPermission(folderUri, takeFlags)
            } catch (e: Exception) {
                Log.w("TypeViewModel", "Could not refresh persistable URI permission for import", e)
            }

            val destFile = context.getDatabasePath("library.db")
            destFile.parentFile?.mkdirs()

            val stagedDb = File(context.cacheDir, "library-import.db")
            if (stagedDb.exists()) {
                stagedDb.delete()
            }

            // 1. Try direct physical file listing first if folder resolves to a physical directory (bypasses SAF caching)
            val physicalDir = getPhysicalFileFromUri(context, folderUri)
            val physicalDbFile =
                if (physicalDir != null && physicalDir.exists() && physicalDir.isDirectory) {
                    physicalDir.listFiles()?.find { file ->
                        val name = file.name ?: ""
                        name.endsWith(".db", ignoreCase = true) || name.endsWith(
                            ".sqlite",
                            ignoreCase = true
                        )
                    }
                } else {
                    null
                }

            if (physicalDbFile != null && physicalDbFile.exists() && physicalDbFile.canRead()) {
                FileInputStream(physicalDbFile).use { input ->
                    FileOutputStream(stagedDb).use { output ->
                        input.copyTo(output)
                        output.flush()
                        output.fd.sync()
                    }
                }
            } else {
                val documentDir = DocumentFile.fromTreeUri(context, folderUri)
                if (documentDir == null || !documentDir.isDirectory) {
                    val prefs =
                        context.getSharedPreferences("culturapp_prefs", Context.MODE_PRIVATE)
                    prefs.edit().remove("saved_db_folder_uri").apply()
                    withContext(Dispatchers.Main) {
                        setStatus(
                            "Permission ou accès au dossier perdu. Veuillez le re-sélectionner.",
                            true
                        )
                    }
                    return@withContext
                }

                val files = documentDir.listFiles()
                if (files == null) {
                    withContext(Dispatchers.Main) {
                        setStatus("Erreur : Impossible de lister les fichiers du dossier", true)
                    }
                    return@withContext
                }

                val dbFile = files.find { file ->
                    val name = file.name ?: ""
                    name.endsWith(".db", ignoreCase = true) || name.endsWith(
                        ".sqlite",
                        ignoreCase = true
                    )
                }

                if (dbFile == null) {
                    withContext(Dispatchers.Main) {
                        setStatus(
                            "Aucun fichier de base de données (.db ou .sqlite) trouvé dans le dossier",
                            true
                        )
                    }
                    return@withContext
                }

                Log.i(
                    "TypeViewModel",
                    "Found database file via SAF: ${dbFile.name}, uri: ${dbFile.uri}"
                )
                scanAndCopyFile(context, dbFile.uri, stagedDb)
            }

            if (stagedDb.length() == 0L) {
                throw IllegalStateException("Le fichier de base de données importé est vide")
            }

            withContext(Dispatchers.Main) {
                try {
                    database.close()
                } catch (e: Exception) {
                    Log.w("TypeViewModel", "Error closing old database", e)
                }
            }

            stagedDb.copyTo(destFile, overwrite = true)

            FileOutputStream(destFile, true).use { fos ->
                fos.flush()
                fos.fd.sync()
            }

            withContext(Dispatchers.Main) {
                reopenLocalDatabase(context)
            }

            stagedDb.delete()

            val prefs = context.getSharedPreferences("culturapp_prefs", Context.MODE_PRIVATE)
            prefs.edit().putString("saved_db_folder_uri", folderUri.toString()).apply()

            // Instantly load the new database data into UI!
            fetchAllLocalData()

            // Copy missing images asynchronously in background without blocking initial DB load
            destFile.parentFile?.let {
                startBackgroundImagesCopy(context, folderUri, physicalDir)
            }
        }
}
