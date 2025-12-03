package com.hozdemir1968.ezanvakti.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.LocalTime
import java.time.temporal.ChronoUnit

@Composable
fun PrayerTimeRow(
    prayerName: String,
    prayerTimeStr: String,
    currentTime: LocalTime)
{
    val prayerTime: LocalTime? = try {
        LocalTime.parse(prayerTimeStr)
    } catch (e: Exception) {
        null
    }
    // Kalan süreyi hesapla ve formatla
    val remainingTimeText = remember(prayerTime, currentTime) {
        if (prayerTime != null) {
            if (currentTime.isBefore(prayerTime)) {
                val duration = ChronoUnit.MINUTES.between(currentTime, prayerTime)
                val hours = duration / 60
                val minutes = duration % 60
                if (hours > 0) "$hours saat $minutes dakika" else "$minutes dakika"
            } else {
                "- "
            }
        } else {
            "N/A"
        }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = prayerName,
            fontWeight = FontWeight.Medium,
            style = MaterialTheme.typography.bodyLarge,
            modifier=Modifier.weight(1f)
        )
        Text(
            text = prayerTimeStr,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.primary,
            modifier=Modifier.weight(1f)
        )
        Text(
            text = remainingTimeText,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.primary,
            modifier=Modifier.weight(2f)
        )
    }
}
