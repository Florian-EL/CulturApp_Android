package com.example.culturapp_android.ui.theme

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp

@Composable
fun CategoriesSelectionDialog(
    currentCategories: Set<String>,
    onDismiss: () -> Unit,
    onConfirm: (Set<String>) -> Unit
) {
    var selectedCategories by remember { mutableStateOf(currentCategories) }

    val allCategories = listOf(
        "FILM" to "Films",
        "SERIE" to "Séries",
        "ROMAN" to "Romans",
        "MANGA" to "Mangas",
        "WEBTOON" to "Webtoons",
        "WATTPAD" to "Wattpad"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Changer le suivi",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Redéfinissez les catégories à afficher dans le menu. Cela ne supprimera pas vos données.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                allCategories.forEach { (key, label) ->
                    val isChecked = selectedCategories.contains(key)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedCategories = if (isChecked) {
                                    selectedCategories - key
                                } else {
                                    selectedCategories + key
                                }
                            }
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = label, style = MaterialTheme.typography.bodyLarge)
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = { checked ->
                                selectedCategories = if (checked) {
                                    selectedCategories + key
                                } else {
                                    selectedCategories - key
                                }
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedCategories) },
                enabled = selectedCategories.isNotEmpty()
            ) {
                Text("Enregistrer")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}

@Composable
fun ResetConfirmationDialog(
    onDismiss: () -> Unit,
    onConfirmResetConfigOnly: () -> Unit,
    onConfirmResetDataAndConfig: () -> Unit
) {
    var resetOption by remember { mutableStateOf("CONFIG_ONLY") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
                Text(
                    text = "Réinitialisation",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Veuillez choisir avec précaution :",
                    style = MaterialTheme.typography.bodyMedium
                )

                // Option 1: Config only
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { resetOption = "CONFIG_ONLY" },
                    colors = CardDefaults.cardColors(
                        containerColor = if (resetOption == "CONFIG_ONLY") {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        }
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        RadioButton(
                            selected = resetOption == "CONFIG_ONLY",
                            onClick = { resetOption = "CONFIG_ONLY" }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Configuration uniquement",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = "Réinitialise vos choix de stockage et de catégories sans supprimer vos œuvres et données.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Option 2: Full reset (Data + Config)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { resetOption = "FULL" },
                    colors = CardDefaults.cardColors(
                        containerColor = if (resetOption == "FULL") {
                            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        }
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        RadioButton(
                            selected = resetOption == "FULL",
                            onClick = { resetOption = "FULL" }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Réinitialisation complète",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = "Supprime toute la base de données locale, les images et réinitialise la configuration. Aucun retour arrière ne sera possible. Si vous aviez sélectionné un stockage dans un dossier externe, celui ci ne sera pas impacté.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (resetOption == "CONFIG_ONLY") {
                        onConfirmResetConfigOnly()
                    } else {
                        onConfirmResetDataAndConfig()
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (resetOption == "FULL") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            ) {
                Text(if (resetOption == "FULL") "Tout supprimer" else "Réinitialiser config")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}

@Composable
fun AboutDialog(
    onDismiss: () -> Unit,
    versionNameOverride: String? = null
) {
    val context = LocalContext.current
    val versionName = remember(context, versionNameOverride) {
        versionNameOverride ?: runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrDefault("1.0.0")
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "À propos de CulturApp",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "CulturApp $versionName",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                Text(
                    text = "CulturApp est gestionnaire de bibliothèque culturelle personnelle. Elle vous permet de répertorier, suivre et noter l'ensemble des oeuvres que vous pouvez lire ou voir",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Idée et développement : ",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Florian EYMER LEPROVOST",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Gestion des données : ",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Vos données sont stockés en local sur votre appareil. CulturApp ne recueille ni ne collecte vos données. Par ailleurs, aucun site tiers n'a accès à vos informations",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Code et développement : ",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = buildAnnotatedString {
                        append("Ce projet est open-source, vous pouvez retrouver son code sur ")
                        withLink(
                            LinkAnnotation.Url("https://github.com/Florian-EL/CulturApp_Android")
                        ) {
                            append("GitHub")
                        }
                        append(". Par ailleurs, ce projet a été codé avec l'aide de Gémini. L'IA m'a accompagné dans certaines étapes du développement, mais la conception, les choix techniques et l'intégration des fonctionnalités restent de mon initiative.")
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Contact et problème : ",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = buildAnnotatedString {
                        append("Retrouvez-moi sur :\n\n")
                        withLink(
                            LinkAnnotation.Url("https://www.linkedin.com/in/florian-eymer-leprovost")
                        ) {
                            append("• LinkedIn")
                        }
                        append("\n")
                        withLink(
                            LinkAnnotation.Url("https://github.com/Florian-EL")
                        ) {
                            append("• GitHub")
                        }
                        append("\n\n")
                        append("Une question, un problème technique ou une suggestion ?\n")
                        append("Vous pouvez me contacter par mail à ")
                        withLink(
                            LinkAnnotation.Url("mailto:florian.eymerleprovost@gmail.com")
                        ) {
                            append("florian.eymerleprovost@gmail.com")
                        }
                        append(".\n\n")
                        append(
                            "N'hésitez pas à joindre une capture d'écran " +
                                    "si elle peut aider à comprendre le problème. " +
                                    "Je ferai de mon mieux pour apporter les corrections " +
                                    "ou améliorations nécessaires."
                        )
                    }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fermer", fontWeight = FontWeight.Bold)
            }
        }
    )
}
