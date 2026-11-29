package com.example.culturapp_android

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.culturapp_android.ui.theme.CitationScreen
import com.example.culturapp_android.ui.theme.EntranceScreen
import com.example.culturapp_android.ui.theme.FilmScreen
import com.example.culturapp_android.ui.theme.FirstLaunchSetupScreen
import com.example.culturapp_android.ui.theme.MangaScreen
import com.example.culturapp_android.ui.theme.RomanScreen
import com.example.culturapp_android.ui.theme.SerieScreen
import com.example.culturapp_android.ui.theme.WattpadScreen
import com.example.culturapp_android.ui.theme.WebtoonScreen
import com.example.culturapp_android.viewmodel.TypeViewModel
import kotlinx.coroutines.launch

enum class AppScreen {
    HOME, FILMS, SERIES, ROMAN, MANGA, WEBTOON, WATTPAD, CITATIONS
}

class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val viewModel: TypeViewModel = viewModel()
            val lifecycleOwner = LocalLifecycleOwner.current

            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        viewModel.refresh()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }

            if (!viewModel.isFirstLaunchCompleted) {
                FirstLaunchSetupScreen(
                    viewModel = viewModel,
                    onCompleted = {
                        viewModel.refresh()
                    }
                )
            } else {
                var currentScreen by remember { mutableStateOf(AppScreen.HOME) }
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val scope = rememberCoroutineScope()

                val permissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestMultiplePermissions()
                ) { permissions ->
                    val allGranted = permissions.entries.all { it.value }
                    if (!allGranted) {
                        android.util.Log.w(
                            "MainActivity",
                            "Certaines permissions de stockage n'ont pas été accordées."
                        )
                    }
                }

                LaunchedEffect(Unit) {
                    val permissionsToRequest = mutableListOf<String>()
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                        permissionsToRequest.add(android.Manifest.permission.READ_MEDIA_IMAGES)
                    } else {
                        permissionsToRequest.add(android.Manifest.permission.READ_EXTERNAL_STORAGE)
                        if (android.os.Build.VERSION.SDK_INT <= android.os.Build.VERSION_CODES.Q) {
                            permissionsToRequest.add(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        }
                    }
                    permissionLauncher.launch(permissionsToRequest.toTypedArray())
                }

                val launcher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.OpenDocumentTree()
                ) { uri ->
                    uri?.let {
                        try {
                            val takeFlags =
                                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                            contentResolver.takePersistableUriPermission(
                                it,
                                takeFlags
                            )
                        } catch (e: Exception) {
                            android.util.Log.e(
                                "MainActivity",
                                "Failed to persist folder permission",
                                e
                            )
                        }
                        viewModel.loadDatabaseFromFolder(it)
                    }
                }

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        ModalDrawerSheet {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "CulturApp",
                                modifier = Modifier.padding(8.dp)
                            )
                            Button(
                                onClick = { launcher.launch(null) },
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                Text("Sélectionner un dossier")
                            }

                            Button(
                                onClick = { viewModel.refresh() },
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                Text("Rafraîchir les données")
                            }

                            if (!viewModel.statusMessage.isNullOrEmpty()) {
                                Spacer(
                                    modifier = Modifier
                                        .height(8.dp)
                                        .weight(1f)
                                )
                                Text(
                                    text = viewModel.statusMessage.toString(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            NavigationDrawerItem(
                                label = { Text("Accueil") },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.Home,
                                        contentDescription = "Accueil"
                                    )
                                },
                                selected = currentScreen == AppScreen.HOME,
                                onClick = {
                                    currentScreen = AppScreen.HOME
                                    scope.launch { drawerState.close() }
                                },
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )

                            NavigationDrawerItem(
                                label = { Text("Citations") },
                                selected = currentScreen == AppScreen.CITATIONS,
                                onClick = {
                                    currentScreen = AppScreen.CITATIONS
                                    scope.launch { drawerState.close() }
                                },
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )

                            if (viewModel.selectedCategories.contains("FILM")) {
                                NavigationDrawerItem(
                                    label = { Text("Films") },
                                    selected = currentScreen == AppScreen.FILMS,
                                    onClick = {
                                        currentScreen = AppScreen.FILMS
                                        scope.launch { drawerState.close() }
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                            }
                            if (viewModel.selectedCategories.contains("SERIE")) {
                                NavigationDrawerItem(
                                    label = { Text("Séries") },
                                    selected = currentScreen == AppScreen.SERIES,
                                    onClick = {
                                        currentScreen = AppScreen.SERIES
                                        scope.launch { drawerState.close() }
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                            }
                            if (viewModel.selectedCategories.contains("ROMAN")) {
                                NavigationDrawerItem(
                                    label = { Text("Roman") },
                                    selected = currentScreen == AppScreen.ROMAN,
                                    onClick = {
                                        currentScreen = AppScreen.ROMAN
                                        scope.launch { drawerState.close() }
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                            }
                            if (viewModel.selectedCategories.contains("MANGA")) {
                                NavigationDrawerItem(
                                    label = { Text("Manga") },
                                    selected = currentScreen == AppScreen.MANGA,
                                    onClick = {
                                        currentScreen = AppScreen.MANGA
                                        scope.launch { drawerState.close() }
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                            }
                            if (viewModel.selectedCategories.contains("WEBTOON")) {
                                NavigationDrawerItem(
                                    label = { Text("Webtoon") },
                                    selected = currentScreen == AppScreen.WEBTOON,
                                    onClick = {
                                        currentScreen = AppScreen.WEBTOON
                                        scope.launch { drawerState.close() }
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                            }
                            if (viewModel.selectedCategories.contains("WATTPAD")) {
                                NavigationDrawerItem(
                                    label = { Text("Wattpad") },
                                    selected = currentScreen == AppScreen.WATTPAD,
                                    onClick = {
                                        currentScreen = AppScreen.WATTPAD
                                        scope.launch { drawerState.close() }
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                            }
                        }
                    }
                ) {
                    Scaffold(
                        topBar = {
                            TopAppBar(
                                title = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.clickable {
                                            currentScreen = AppScreen.HOME
                                        }
                                    ) {
                                        Text("CulturApp")
                                        if (viewModel.isLoading) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                strokeWidth = 2.dp
                                            )
                                        }
                                    }
                                },
                                navigationIcon = {
                                    IconButton(onClick = {
                                        scope.launch {
                                            if (drawerState.isClosed) drawerState.open() else drawerState.close()
                                        }
                                    }) {
                                        Icon(
                                            imageVector = Icons.Default.Menu,
                                            contentDescription = "Menu"
                                        )
                                    }
                                }
                            )
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .padding(innerPadding)
                                .fillMaxSize()
                        ) {
                            when (currentScreen) {
                                AppScreen.HOME -> EntranceScreen(
                                    films = viewModel.film,
                                    series = viewModel.serie,
                                    romans = viewModel.romans,
                                    mangas = viewModel.mangas,
                                    webtoon = viewModel.webtoon,
                                    wattpad = viewModel.wattpad,
                                    citations = viewModel.citations,
                                    imagesVersion = viewModel.imagesVersion,
                                    selectedCategories = viewModel.selectedCategories,
                                    onNavigateToScreen = { screen -> currentScreen = screen }
                                )

                                AppScreen.FILMS -> FilmScreen(
                                    film = viewModel.film,
                                    imagesVersion = viewModel.imagesVersion,
                                    onSaveFilm = { viewModel.saveFilm(it) },
                                    onDeleteFilm = { viewModel.deleteFilm(it) }
                                )

                                AppScreen.SERIES -> SerieScreen(
                                    serie = viewModel.serie,
                                    imagesVersion = viewModel.imagesVersion,
                                    onSaveSerie = { viewModel.saveSerie(it) },
                                    onDeleteSerie = { viewModel.deleteSerie(it) }
                                )

                                AppScreen.ROMAN -> RomanScreen(
                                    roman = viewModel.romans,
                                    imagesVersion = viewModel.imagesVersion,
                                    onSaveRoman = { viewModel.saveRoman(it) },
                                    onDeleteRoman = { viewModel.deleteRoman(it) }
                                )

                                AppScreen.MANGA -> MangaScreen(
                                    manga = viewModel.mangas,
                                    imagesVersion = viewModel.imagesVersion,
                                    onSaveManga = { viewModel.saveManga(it) },
                                    onDeleteManga = { viewModel.deleteManga(it) }
                                )

                                AppScreen.WEBTOON -> WebtoonScreen(
                                    webtoon = viewModel.webtoon,
                                    imagesVersion = viewModel.imagesVersion,
                                    onSaveWebtoon = { viewModel.saveWebtoon(it) },
                                    onDeleteWebtoon = { viewModel.deleteWebtoon(it) }
                                )

                                AppScreen.WATTPAD -> WattpadScreen(
                                    wattpad = viewModel.wattpad,
                                    imagesVersion = viewModel.imagesVersion,
                                    onSaveWattpad = { viewModel.saveWattpad(it) },
                                    onDeleteWattpad = { viewModel.deleteWattpad(it) }
                                )

                                AppScreen.CITATIONS -> CitationScreen(
                                    citations = viewModel.citations,
                                    films = viewModel.film,
                                    series = viewModel.serie,
                                    romans = viewModel.romans,
                                    mangas = viewModel.mangas,
                                    webtoons = viewModel.webtoon,
                                    wattpads = viewModel.wattpad,
                                    imagesVersion = viewModel.imagesVersion,
                                    onSaveCitation = { viewModel.saveCitation(it) },
                                    onDeleteCitation = { viewModel.deleteCitation(it) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
