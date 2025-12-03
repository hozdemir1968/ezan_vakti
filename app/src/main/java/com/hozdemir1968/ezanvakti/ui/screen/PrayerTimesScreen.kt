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
import com.hozdemir1968.ezanvakti.ui.component.PrayerTimesRow
import com.hozdemir1968.ezanvakti.data.model.PrayerTime
import com.hozdemir1968.ezanvakti.ui.component.LoadingComponent
import com.hozdemir1968.ezanvakti.ui.viewmodel.PrayerTimeViewModel

@Composable
fun PrayerTimesScreen(
    viewModel: PrayerTimeViewModel
) {
    val prayerTimes by viewModel.prayerTimes.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        if (isLoading) {
            LoadingComponent()
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                if (prayerTimes.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Namaz vakti bilgisi bulunamadı")
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = prayerTimes,
                            key = { it.id }
                        ) { prayerTime ->
                            PrayerTimeItem(prayerTime = prayerTime)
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
fun PrayerTimeItem(prayerTime: PrayerTime) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = prayerTime.getFormattedGregorianDate(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Text(
                text = prayerTime.getFormattedHijriDate(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            PrayerTimesRow("İmsak", prayerTime.getFormattedFajr())
            PrayerTimesRow("Güneş", prayerTime.getFormattedSunrise())
            PrayerTimesRow("Öğle", prayerTime.getFormattedDhuhr())
            PrayerTimesRow("İkindi", prayerTime.getFormattedAsr())
            PrayerTimesRow("Akşam", prayerTime.getFormattedMaghrib())
            PrayerTimesRow("Yatsı", prayerTime.getFormattedIsha())
        }
    }
}
