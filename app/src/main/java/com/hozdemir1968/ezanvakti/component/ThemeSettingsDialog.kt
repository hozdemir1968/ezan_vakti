package com.hozdemir1968.ezanvakti.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hozdemir1968.ezanvakti.data.model.ThemeSettings

@Composable
fun ThemeSettingsDialog(
    themeSettings: ThemeSettings,
    onSettingsChange: (ThemeSettings) -> Unit,
    onDismiss: () -> Unit
) {
    var currentSettings by remember { mutableStateOf(themeSettings) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Tema Ayarları", style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // System Theme Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Sistem temasını kullan",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "Cihazınızın karanlık/açık moduna göre otomatik ayarlanır",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = currentSettings.useSystemTheme,
                        onCheckedChange = {
                            currentSettings = currentSettings.copy(useSystemTheme = it)
                        }
                    )
                }

                // Dark Mode Switch (sadece system theme kapalıysa aktif)
                if (!currentSettings.useSystemTheme) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Karanlık Mod",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = "Uygulamayı karanlık modda kullan",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = currentSettings.darkMode,
                            onCheckedChange = {
                                currentSettings = currentSettings.copy(darkMode = it)
                            }
                        )
                    }
                }

                // Theme Preview
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (currentSettings.useSystemTheme) {
                            MaterialTheme.colorScheme.surfaceVariant
                        } else if (currentSettings.darkMode) {
                            MaterialTheme.colorScheme.surface
                        } else {
                            MaterialTheme.colorScheme.background
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (currentSettings.useSystemTheme) {
                                Icons.Default.Settings
                            } else if (currentSettings.darkMode) {
                                Icons.Default.Settings
                            } else {
                                Icons.Default.Settings
                            },
                            contentDescription = "Theme Preview",
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when {
                                currentSettings.useSystemTheme -> "Sistem Teması"
                                currentSettings.darkMode -> "Karanlık Mod"
                                else -> "Açık Mod"
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSettingsChange(currentSettings)
                    onDismiss()
                }
            ) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal")
            }
        }
    )
}