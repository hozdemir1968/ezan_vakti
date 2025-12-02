package com.hozdemir1968.ezanvakti.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.hozdemir1968.ezanvakti.data.model.Town
import com.hozdemir1968.ezanvakti.ui.component.LoadingComponent
import com.hozdemir1968.ezanvakti.ui.viewmodel.PrayerTimeViewModel

@Composable
fun TownScreen(
    viewModel: PrayerTimeViewModel,
    navController: NavController
) {
    val towns by viewModel.towns.collectAsState()
    val selectedCity by viewModel.selectedCity.collectAsState()
    val selectedCountry by viewModel.selectedCountry.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        if (isLoading) {
            LoadingComponent()
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Text(
                    text = "İlçeler - ${selectedCity?.name ?: ""}",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                if (towns.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("İlçe bulunamadı")
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = towns,
                            key = { it.id }
                        ) { town ->
                            TownItem(
                                town = town,
                                onTownSelected = {
                                    viewModel.selectTown(
                                        town = it,
                                        cityName = selectedCity?.name ?: "",
                                        countryName = selectedCountry?.name ?: ""
                                    )
                                    navController.navigate("prayertimes")
                                }
                            )
                        }
                    }
                }
            }
        }

        // Error Dialog
        errorMessage?.let { message ->
            AlertDialog(
                onDismissRequest = { viewModel.clearError() },
                title = { Text("Hata") },
                text = { Text(message) },
                confirmButton = {
                    Button(onClick = { viewModel.clearError() }) {
                        Text("Tamam")
                    }
                }
            )
        }
    }
}

@Composable
fun TownItem(
    town: Town,
    onTownSelected: (Town) -> Unit
) {
    Card(
        onClick = { onTownSelected(town) },
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = town.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
        }
    }
}