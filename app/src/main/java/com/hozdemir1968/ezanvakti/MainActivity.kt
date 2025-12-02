package com.hozdemir1968.ezanvakti

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.hozdemir1968.ezanvakti.component.PreferencesManager
import com.hozdemir1968.ezanvakti.data.api.NetworkModule
import com.hozdemir1968.ezanvakti.data.repository.PrayerTimeRepository
import com.hozdemir1968.ezanvakti.ui.screen.CityScreen
import com.hozdemir1968.ezanvakti.ui.screen.CountryScreen
import com.hozdemir1968.ezanvakti.ui.screen.TownScreen
import com.hozdemir1968.ezanvakti.ui.theme.EzanVaktiTheme
import com.hozdemir1968.ezanvakti.ui.viewmodel.PrayerTimeViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import com.hozdemir1968.ezanvakti.ui.component.DrawerContent
import androidx.navigation.compose.currentBackStackEntryAsState
import com.hozdemir1968.ezanvakti.data.db.AppDatabase
import com.hozdemir1968.ezanvakti.data.db.CacheManager
import com.hozdemir1968.ezanvakti.data.db.SimpleCacheManager
import com.hozdemir1968.ezanvakti.data.model.ThemeSettings
import com.hozdemir1968.ezanvakti.ui.screen.PrayerTimeScreen
import com.hozdemir1968.ezanvakti.ui.screen.PrayerTimesScreen
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    @ExperimentalMaterial3Api
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val preferencesManager = PreferencesManager(this)
        val database = try {
            AppDatabase.getInstance(this)
        } catch (e: Exception) {
            null
        }
        val cacheManager = database?.let { db ->
            CacheManager(db.prayerTimeDao(), db.dailyDao())
        }

        enableEdgeToEdge()
        setContent {
            val themeSettings by preferencesManager.themeSettings.collectAsState(
                initial = ThemeSettings(darkMode = false, useSystemTheme = true)
            )
            val systemDarkTheme = isSystemInDarkTheme()
            val darkTheme = when {
                themeSettings.useSystemTheme -> systemDarkTheme
                else -> themeSettings.darkMode
            }
            EzanVaktiTheme(darkTheme = darkTheme) {
                val navController = rememberNavController()
                val viewModel = remember {
                    PrayerTimeViewModel(
                        PrayerTimeRepository(
                            NetworkModule.apiService, cacheManager ?: createSimpleCacheManager()
                        ), preferencesManager
                    )
                }

                val coroutineScope = rememberCoroutineScope()
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val currentBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = currentBackStackEntry?.destination?.route ?: "prayertime"
                val savedTownInfo by viewModel.savedTownInfo.collectAsState()

                ModalNavigationDrawer(
                    drawerState = drawerState, drawerContent = {
                        DrawerContent(
                            drawerState = drawerState,
                            coroutineScope = coroutineScope,
                            currentRoute = currentRoute,
                            selectedTown = viewModel.selectedTown.collectAsState().value?.name,
                            isDarkMode = themeSettings.darkMode,
                            useSystemTheme = themeSettings.useSystemTheme,
                            onItemClick = { route ->
                                navController.navigate(route) {
                                    launchSingleTop = true
                                }
                            },
                            onChangeTownClick = {
                                viewModel.clearSavedTown()
                                navController.navigate("countries") {
                                    popUpTo("prayertime") { inclusive = true }
                                }
                            },
                            onDarkModeToggle = { isDarkMode ->
                                coroutineScope.launch {
                                    preferencesManager.setUseSystemTheme(false)
                                    preferencesManager.setDarkMode(isDarkMode)
                                }
                            },
                            onSystemThemeToggle = { useSystem ->
                                coroutineScope.launch {
                                    preferencesManager.setUseSystemTheme(useSystem)
                                }
                            })
                    }) {
                    Scaffold(
                        topBar = {
                            TopAppBar(title = {
                                Text(
                                    text = when (currentRoute) {
                                    "prayertime" -> "Bugünün Vakitleri - ${savedTownInfo?.townName}"
                                    "prayertimes" -> "Aylık Vakitler - ${savedTownInfo?.townName}"
                                    "countries" -> "Ülkeler"
                                    "cities" -> "Şehirler"
                                    "towns" -> "İlçeler"
                                    else -> "Namaz Vakitleri"
                                })
                            }, navigationIcon = {
                                IconButton(
                                    onClick = {
                                        coroutineScope.launch {
                                            drawerState.open()
                                        }
                                    }) {
                                    Icon(
                                        imageVector = Icons.Default.Menu,
                                        contentDescription = "Menu"
                                    )
                                }
                            })
                        }) { paddingValues ->
                        NavHost(
                            navController = navController,
                            startDestination = "prayertime",
                            modifier = Modifier.padding(paddingValues)
                        ) {
                            composable("prayertime") {
                                PrayerTimeScreen(viewModel = viewModel)
                            }
                            composable("prayertimes") {
                                PrayerTimesScreen(viewModel = viewModel)
                            }
                            composable("countries") {
                                CountryScreen(
                                    viewModel = viewModel, navController = navController
                                )
                            }
                            composable("cities") {
                                CityScreen(
                                    viewModel = viewModel, navController = navController
                                )
                            }
                            composable("towns") {
                                TownScreen(
                                    viewModel = viewModel, navController = navController
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun createSimpleCacheManager(): SimpleCacheManager {
    return SimpleCacheManager()
}
