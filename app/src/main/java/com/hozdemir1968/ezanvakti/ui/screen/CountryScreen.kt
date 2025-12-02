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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.hozdemir1968.ezanvakti.data.model.Country
import com.hozdemir1968.ezanvakti.ui.component.LoadingComponent
import com.hozdemir1968.ezanvakti.ui.viewmodel.PrayerTimeViewModel

@Composable
fun CountryScreen(
    viewModel: PrayerTimeViewModel,
    navController: NavController
) {
    val countries by viewModel.countries.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    LaunchedEffect(Unit) {
        if (countries.isEmpty()) {
            viewModel.loadCountries()
        }
    }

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
                    text = "Ülkeler",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items=countries,
                        key={ it.id }
                    ) { country ->
                        CountryItem(
                            country = country,
                            onCountrySelected = {
                                viewModel.selectCountry(it)
                                navController.navigate("cities")
                            }
                        )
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
fun CountryItem(
    country: Country,
    onCountrySelected: (Country) -> Unit
) {
    Card(
        onClick = { onCountrySelected(country) },
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = country.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            country.code.let { code ->
                Text(
                    text = "Kod: $code",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}