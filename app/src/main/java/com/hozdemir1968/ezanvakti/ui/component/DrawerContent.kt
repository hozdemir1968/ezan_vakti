package com.hozdemir1968.ezanvakti.ui.component
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun DrawerContent(
    drawerState: DrawerState,
    coroutineScope: CoroutineScope,
    currentRoute: String,
    selectedTown: String?,
    isDarkMode: Boolean,
    useSystemTheme: Boolean,
    onItemClick: (String) -> Unit,
    onChangeTownClick: () -> Unit,
    onDarkModeToggle: (Boolean) -> Unit,
    onSystemThemeToggle: (Boolean) -> Unit
) {
    val systemIsDark = isSystemInDarkTheme()
    val currentTheme = when {
        useSystemTheme -> if (systemIsDark) "Sistem (Karanlık)" else "Sistem (Açık)"
        isDarkMode -> "Karanlık Mod"
        else -> "Açık Mod"
    }

    ModalDrawerSheet {
        Spacer(Modifier.height(12.dp))

        // Header
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Namaz Vakitleri",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            // Seçili ilçe bilgisi
            selectedTown?.let { townName ->
                Text(
                    text = "📍 $townName",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            } ?: run {
                Text(
                    text = "📍 İlçe seçilmedi",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            // Tema bilgisi
            Text(
                text = "🎨 $currentTheme",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Spacer(Modifier.height(16.dp))

        // Ana Menü Items
        Text(
            text = "MENÜ",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        // Bugünün Vakitleri
        NavigationDrawerItem(
            label = { Text("Bugünün Vakitleri") },
            selected = currentRoute == "prayertime",
            icon = { Icon(Icons.Default.Menu, "Bugün") },
            colors = NavigationDrawerItemDefaults.colors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                unselectedContainerColor = MaterialTheme.colorScheme.surface
            ),
            onClick = {
                coroutineScope.launch { drawerState.close() }
                onItemClick("prayertime")
            },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )

        // Tüm Vakitler
        NavigationDrawerItem(
            label = { Text("Tüm Vakitler") },
            selected = currentRoute == "prayertimes",
            icon = { Icon(Icons.Default.Menu, "Tümü") },
            colors = NavigationDrawerItemDefaults.colors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                unselectedContainerColor = MaterialTheme.colorScheme.surface
            ),
            onClick = {
                coroutineScope.launch { drawerState.close() }
                onItemClick("prayertimes")
            },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )

        Divider(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp),
            thickness = 0.5.dp
        )

        // Ayarlar Başlığı
        Text(
            text = "AYARLAR",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        // İlçe Değiştir
        NavigationDrawerItem(
            label = { Text("İlçe Değiştir") },
            selected = false,
            icon = { Icon(Icons.Default.LocationOn, "İlçe") },
            onClick = {
                coroutineScope.launch { drawerState.close() }
                onChangeTownClick()
            },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Tema Ayarları Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                // Başlık
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Tema",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Tema Ayarları",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // System Theme Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Sistem Teması",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "Cihaz ayarlarını takip et",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = useSystemTheme,
                        onCheckedChange = onSystemThemeToggle
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Dark Mode Toggle (sadece system theme kapalıysa aktif)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (isDarkMode) {
                                Icons.Filled.Settings
                            } else {
                                Icons.Filled.Settings
                            },
                            contentDescription = "Dark Mode",
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isDarkMode) "Karanlık Mod" else "Açık Mod",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (useSystemTheme) {
                                Text(
                                    text = "Sistem teması aktif",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    Switch(
                        checked = isDarkMode,
                        onCheckedChange = onDarkModeToggle,
                        enabled = !useSystemTheme // System theme aktifse disabled
                    )
                }

                // Mevcut tema bilgisi
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Mevcut tema: $currentTheme",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Versiyon bilgisi (opsiyonel)
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = "v1.0.0",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .align(Alignment.CenterHorizontally)
        )
    }
}

sealed class DrawerMenu(val title: String, val icon: ImageVector, val route: String?, val isToggle: Boolean = false) {
    object PrayerTime : DrawerMenu(
        title = "Bugünün Vakitleri",
        icon = Icons.Default.Menu,
        route = "prayertime",
        isToggle=false
    )
    object PrayerTimes : DrawerMenu(
        title = "Aylık Vakitler",
        icon = Icons.Default.Menu,
        route = "prayertimes"
    )
    object ChangeTown : DrawerMenu(
        title = "Şehir Değiştir",
        icon = Icons.Default.LocationOn,
        route = "countries"
    )

    object DarkModeToggle : DrawerMenu(
        title = "Karanlık Mod",
        icon = Icons.Default.Settings,
        route = null,
        isToggle = true // 👈 Bu bir toggle item
    )

    companion object {
        val mainItems = listOf(PrayerTime, PrayerTimes)
        val actionItems=listOf(ChangeTown)
    }
}