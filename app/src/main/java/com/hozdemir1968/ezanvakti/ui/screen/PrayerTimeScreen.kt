package com.hozdemir1968.ezanvakti.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hozdemir1968.ezanvakti.ui.component.PrayerTimeRow
import com.hozdemir1968.ezanvakti.data.model.Daily
import com.hozdemir1968.ezanvakti.data.model.PrayerTime
import com.hozdemir1968.ezanvakti.ui.component.LoadingComponent
import com.hozdemir1968.ezanvakti.ui.viewmodel.PrayerTimeViewModel
import kotlinx.coroutines.delay
import java.time.LocalTime

@Composable
fun PrayerTimeScreen(
    viewModel: PrayerTimeViewModel
) {
    val prayerTimes by viewModel.prayerTimes.collectAsState()
    val selectedTown by viewModel.selectedTown.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val daily by viewModel.daily.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    val todayPrayerTime = prayerTimes.firstOrNull()
    val emptyDaily= Daily(
        id =0,
        dayOfYear = 0,
        verse = "",
        verseSource = "",
        hadith = "",
        hadithSource = "",
        pray = "",
        praySource = ""
    )
    val todayDaily = daily ?: emptyDaily

    var currentTime by remember { mutableStateOf(LocalTime.now()) }

    LaunchedEffect(Unit) { // Unit key'i sayesinde bu sadece bir kere başlatılır
        while (true) {
            delay(10_000) // 10 saniye bekle (10000 milisaniye)
            currentTime = LocalTime.now() // State'i güncelleyerek recomposition'ı tetikleriz
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (isLoading) {
            LoadingComponent()
        } else if (todayPrayerTime != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                TodayCard(prayerTime = todayPrayerTime, currentTime= currentTime)
                Spacer(modifier = Modifier.height(16.dp))
                DailyCard(
                    daily = todayDaily
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        } else {
            EmptyState(
                onRetry = {
                    selectedTown?.id?.let { viewModel.loadPrayerTimesDaily(it) }
                }
            )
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
fun TodayCard(
    prayerTime: PrayerTime,
    currentTime: LocalTime
) {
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Text(
                    text = "Vakit",
                    fontWeight = FontWeight.Medium,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier=Modifier.weight(1f)
                )
                Text(
                    text = "Vakti",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier=Modifier.weight(1f)
                )
                Text(
                    text = "Kalan Süre",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier=Modifier.weight(2f)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            PrayerTimeRow("İmsak", prayerTime.getFormattedFajr(), currentTime)
            PrayerTimeRow("Güneş", prayerTime.getFormattedSunrise(), currentTime)
            PrayerTimeRow("Öğle", prayerTime.getFormattedDhuhr(), currentTime)
            PrayerTimeRow("İkindi", prayerTime.getFormattedAsr(), currentTime)
            PrayerTimeRow("Akşam", prayerTime.getFormattedMaghrib(), currentTime)
            PrayerTimeRow("Yatsı", prayerTime.getFormattedIsha(), currentTime)
        }
    }
}

@Composable
fun DailyCard(
    daily: Daily
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Günün Ayeti",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = daily.verse ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = daily.verseSource ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Günün Hadisi",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = daily.hadith ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = daily.hadithSource ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Günün Duası",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = daily.pray ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = daily.praySource ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun EmptyState(onRetry: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Menu,
                contentDescription = "Empty",
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "Namaz vakti bilgisi bulunamadı",
                style = MaterialTheme.typography.bodyLarge
            )

            Button(onClick = onRetry) {
                Text("Tekrar Dene")
            }
        }
    }
}
