package com.example.culturapp_android.ui.theme

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.culturapp_android.viewmodel.TypeViewModel

@Composable
fun FirstLaunchSetupScreen(
    viewModel: TypeViewModel,
    onCompleted: () -> Unit
) {
    var step by remember { mutableStateOf(1) }

    // Categories selection state
    var selectedCategories by remember {
        mutableStateOf(viewModel.selectedCategories)
    }

    // Storage mode state: "INTERNAL" or "EXTERNAL"
    var storageMode by remember { mutableStateOf("INTERNAL") }
    var selectedFolderUri by remember { mutableStateOf<Uri?>(null) }

    // Existing tables and keep option
    val existingTables = remember { viewModel.getExistingTables() }
    var keepExisting by remember { mutableStateOf(true) }

    val folderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        uri?.let {
            selectedFolderUri = it
            storageMode = "EXTERNAL"
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Bienvenue sur CulturApp",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            // Step indicators
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 1..4) {
                    Badge(
                        containerColor = if (step == i) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "Étape $i",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            color = if (step == i) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            when (step) {
                1 -> {
                    // Step 1: Category Selection
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "1. Choix des catégories de contenu",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Sélectionnez les catégories que vous souhaitez afficher et gérer dans l'application :",
                                style = MaterialTheme.typography.bodyMedium
                            )

                            val allCats = listOf(
                                "FILM" to "Films",
                                "SERIE" to "Séries",
                                "ROMAN" to "Romans",
                                "MANGA" to "Mangas",
                                "WEBTOON" to "Webtoons",
                                "WATTPAD" to "Wattpad"
                            )

                            allCats.forEach { (key, label) ->
                                val checked = selectedCategories.contains(key)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = label, style = MaterialTheme.typography.bodyLarge)
                                    Checkbox(
                                        checked = checked,
                                        onCheckedChange = { isChecked ->
                                            selectedCategories = if (isChecked) {
                                                selectedCategories + key
                                            } else {
                                                selectedCategories - key
                                            }
                                        }
                                    )
                                }
                            }

                            HorizontalDivider()
                            Text(
                                text = "Une section Citation sera créé automatiquement.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    Button(
                        onClick = { step = 2 },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = selectedCategories.isNotEmpty()
                    ) {
                        Text("Suivant : Choisir le stockage")
                    }
                }

                2 -> {
                    // Step 2: Storage Selection
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "2. Emplacement du stockage des données",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Où souhaitez-vous stocker les données de votre bibliothèque ?",
                                style = MaterialTheme.typography.bodyMedium
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { storageMode = "INTERNAL" },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = storageMode == "INTERNAL",
                                    onClick = { storageMode = "INTERNAL" }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Stockage interne (Recommandé)",
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "La base de données est gérée en interne par l'application.",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        storageMode = "EXTERNAL"
                                        folderLauncher.launch(null)
                                    },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = storageMode == "EXTERNAL",
                                    onClick = {
                                        storageMode = "EXTERNAL"
                                        folderLauncher.launch(null)
                                    }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Dossier externe / Personnalisé",
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = if (selectedFolderUri != null) "Dossier sélectionné : ${selectedFolderUri?.lastPathSegment}" else "Cliquez pour choisir un dossier",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }

                            if (storageMode == "EXTERNAL") {
                                Button(onClick = { folderLauncher.launch(null) }) {
                                    Text("Sélectionner un dossier")
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { step = 1 },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Retour")
                        }
                        Button(
                            onClick = { step = 3 },
                            modifier = Modifier.weight(1f),
                            enabled = storageMode == "INTERNAL" || selectedFolderUri != null
                        ) {
                            Text("Suivant : Vérification")
                        }
                    }
                }

                3 -> {
                    // Step 3: Tables check & Coherence
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "3. Vérification des tables & Cohérence",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            if (existingTables.isNotEmpty()) {
                                Text(
                                    text = "Tables existantes détectées : ${
                                        existingTables.joinToString(
                                            ", "
                                        )
                                    }",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Souhaitez-vous conserver ces tables existantes ou les réinitialiser / recréer en fonction de vos choix ?",
                                    style = MaterialTheme.typography.bodyMedium
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Conserver les tables existantes")
                                    Switch(
                                        checked = keepExisting,
                                        onCheckedChange = { keepExisting = it }
                                    )
                                }

                                val expectedTables =
                                    selectedCategories.map { it.lowercase() } + "citation"
                                val missingTables =
                                    expectedTables.filter { exp -> !existingTables.contains(exp) }
                                if (!keepExisting) {
                                    Text(
                                        text = "En cas de réinitialisation, les tables correspondantes aux catégories sélectionnées seront créées proprement à partir des classes.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                } else if (missingTables.isNotEmpty()) {
                                    Text(
                                        text = "Attention : Certaines catégories sélectionnées n'ont pas de table existante (${
                                            missingTables.joinToString(
                                                ", "
                                            )
                                        }). Elles seront créées automatiquement.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                } else {
                                    Text(
                                        text = "Pas de conflit entre vos choix et vos tables existantes.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            } else {
                                Text(
                                    text = "Aucune table existante détectée. Les tables pour les catégories sélectionnées (ainsi que la table obligatoire 'citation') seront créées automatiquement à partir des classes de données.",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { step = 2 },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Retour")
                        }
                        Button(
                            onClick = { step = 4 },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Suivant : Récapitulatif")
                        }
                    }
                }

                4 -> {
                    // Step 4: Validation and Launch
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "4. Validation finale",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Catégories sélectionnées : ${
                                    selectedCategories.joinToString(
                                        ", "
                                    )
                                }",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            val storageDesc =
                                if (storageMode == "INTERNAL") "Interne" else "Dossier externe (${selectedFolderUri?.lastPathSegment ?: ""})"
                            Text(
                                text = "Stockage : $storageDesc",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            val tablesDesc =
                                if (existingTables.isEmpty() || !keepExisting) "Création / Réinitialisation des tables" else "Conservation des tables existantes"
                            Text(
                                text = "Gestion des tables : $tablesDesc",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    Button(
                        onClick = {
                            viewModel.completeSetup(
                                categories = selectedCategories,
                                storageUri = if (storageMode == "EXTERNAL") selectedFolderUri else null,
                                keepExisting = existingTables.isEmpty() || keepExisting
                            )
                            onCompleted()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Valider et lancer l'application", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { step = 3 },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Retour")
                    }
                }
            }
        }
    }
}
