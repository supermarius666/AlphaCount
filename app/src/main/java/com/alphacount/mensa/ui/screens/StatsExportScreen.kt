package com.alphacount.mensa.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alphacount.mensa.data.DailySummaryStats
import com.alphacount.mensa.ui.MealViewModel
import com.alphacount.mensa.ui.MensaUiState
import com.alphacount.mensa.ui.assets.CustomUiAssetImage
import com.alphacount.mensa.ui.assets.CustomUiAssets
import com.alphacount.mensa.ui.theme.DangerRed
import com.alphacount.mensa.ui.theme.ManButtonBg
import com.alphacount.mensa.ui.theme.NavyOnPrimary
import com.alphacount.mensa.ui.theme.NavyPrimary
import com.alphacount.mensa.ui.theme.OtherButtonBg
import com.alphacount.mensa.ui.theme.SurfaceWhite
import com.alphacount.mensa.ui.theme.WomanButtonBg
import java.util.Locale

@Composable
fun StatsExportScreen(
    uiState: MensaUiState,
    suggestedFileName: () -> String,
    onExportScopeChange: (Boolean) -> Unit,
    onSaveCsvToUri: (Uri) -> Unit,
    onRequestShareCsv: ((Intent) -> Unit) -> Unit,
    onClearPastNames: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    var showClearNamesConfirm by remember { mutableStateOf(false) }

    val createCsvDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        if (uri != null) {
            onSaveCsvToUri(uri)
        }
    }

    if (showClearNamesConfirm) {
        AlertDialog(
            onDismissRequest = { showClearNamesConfirm = false },
            title = { Text("Svuota nomi giornate passate") },
            text = {
                Text(
                    "Verrà rimosso definitivamente il campo nome da ${uiState.pastNamedMealsCount} " +
                        "registrazioni antecedenti a oggi (${uiState.todayDate}). " +
                        "Tutti i conteggi, orari, generi e bis resteranno intatti."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearNamesConfirm = false
                        onClearPastNames()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("Svuota nomi")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearNamesConfirm = false }) {
                    Text("Annulla")
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Statistiche & Export CSV",
            style = MaterialTheme.typography.titleLarge,
            color = NavyPrimary
        )

        // 1. Card Esportazione CSV (Privacy by Design)
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Esportazione Dati CSV (Anonima)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary
                )
                Text(
                    text = "Formato colonne: data,ora,genere,is_bis — I nomi di chiamata non vengono mai inclusi nel file esportato.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !uiState.exportOnlyToday,
                        onClick = { onExportScopeChange(false) },
                        label = { Text("Tutto lo storico (per ML)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NavyPrimary,
                            selectedLabelColor = NavyOnPrimary
                        )
                    )
                    FilterChip(
                        selected = uiState.exportOnlyToday,
                        onClick = { onExportScopeChange(true) },
                        label = { Text("Solo oggi") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NavyPrimary,
                            selectedLabelColor = NavyOnPrimary
                        )
                    )
                }

                // Pulsante primario Storage Access Framework con icona custom `ui_ic_export_csv.png`
                Button(
                    onClick = {
                        createCsvDocumentLauncher.launch(suggestedFileName())
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NavyPrimary,
                        contentColor = NavyOnPrimary
                    )
                ) {
                    CustomUiAssetImage(
                        fileName = CustomUiAssets.IC_EXPORT_CSV,
                        contentDescription = "Esporta CSV",
                        fallbackIcon = Icons.Filled.Download,
                        fallbackTint = NavyOnPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Esporta CSV (Salva file)",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Pulsante secondario Share Sheet Android (WhatsApp / Drive / Email)
                OutlinedButton(
                    onClick = {
                        onRequestShareCsv { chooserIntent ->
                            context.startActivity(chooserIntent)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = "Condividi CSV",
                        tint = NavyPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Condividi CSV (Share Sheet)",
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary
                    )
                }
            }
        }

        // 2. Riepilogo Giornata Odierna
        SummaryStatsCard(
            title = "Riepilogo Oggi (${uiState.todayDate})",
            uniquePeople = uiState.todayStats.uniquePeople,
            bisCount = uiState.todayStats.bisCount,
            totalPortions = uiState.todayStats.totalPortions,
            menCount = uiState.todayStats.menCount,
            womenCount = uiState.todayStats.womenCount,
            otherCount = uiState.todayStats.otherCount,
            subtitle = null
        )

        // 3. Riepilogo Storico Complessivo
        val hist = uiState.historicalTotals
        val avgText = if (hist.totalDays > 0) {
            String.format(Locale.ITALIAN, "%.1f persone/giornata su %d giornate", hist.avgPeoplePerDay, hist.totalDays)
        } else {
            "Nessuna giornata registrata"
        }
        SummaryStatsCard(
            title = "Riepilogo Storico Complessivo",
            uniquePeople = hist.totalUniquePeople,
            bisCount = hist.totalBis,
            totalPortions = hist.totalPortions,
            menCount = hist.totalMen,
            womenCount = hist.totalWomen,
            otherCount = hist.totalOther,
            subtitle = avgText
        )

        // 4. Lista Storico Singole Domeniche / Giornate
        if (uiState.allDailySummaries.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Storico per Giornata",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary
                    )
                    uiState.allDailySummaries.take(20).forEachIndexed { index, day ->
                        if (index > 0) HorizontalDivider()
                        DailyHistoryRow(day = day)
                    }
                }
            }
        }

        // 5. Sezione Privacy: pulizia nomi giornate passate
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Igiene Privacy Locale",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary
                )
                Text(
                    text = "Nomi temporanei ancora salvati in giornate precedenti a oggi: ${uiState.pastNamedMealsCount}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = { showClearNamesConfirm = true },
                    enabled = uiState.pastNamedMealsCount > 0,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = null,
                        tint = if (uiState.pastNamedMealsCount > 0) DangerRed else MaterialTheme.colorScheme.outline
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Svuota nomi giornate passate",
                        fontWeight = FontWeight.Bold,
                        color = if (uiState.pastNamedMealsCount > 0) DangerRed else MaterialTheme.colorScheme.outline
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun SummaryStatsCard(
    title: String,
    uniquePeople: Int,
    bisCount: Int,
    totalPortions: Int,
    menCount: Int,
    womenCount: Int,
    otherCount: Int,
    subtitle: String?
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatBox(label = "Persone uniche", value = uniquePeople)
                StatBox(label = "Totale Bis", value = bisCount)
                StatBox(label = "Totale Porzioni", value = totalPortions)
            }

            HorizontalDivider()

            Text(
                text = "Distribuzione Persone (Uomo / Donna / Altro)",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )

            GenderDistributionBar(
                label = "Uomo",
                count = menCount,
                total = uniquePeople,
                barColor = ManButtonBg
            )
            GenderDistributionBar(
                label = "Donna",
                count = womenCount,
                total = uniquePeople,
                barColor = WomanButtonBg
            )
            GenderDistributionBar(
                label = "Altro",
                count = otherCount,
                total = uniquePeople,
                barColor = OtherButtonBg
            )
        }
    }
}

@Composable
private fun StatBox(label: String, value: Int) {
    Column {
        Text(
            text = value.toString(),
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = NavyPrimary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun GenderDistributionBar(
    label: String,
    count: Int,
    total: Int,
    barColor: Color
) {
    val fraction = if (total > 0) (count.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
    val pctText = String.format(Locale.ITALIAN, "%.1f%%", fraction * 100f)

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, fontWeight = FontWeight.SemiBold)
            Text(
                text = "$count ($pctText)",
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
            )
        }
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(RoundedCornerShape(6.dp)),
            color = barColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
private fun DailyHistoryRow(day: DailySummaryStats) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = MealViewModel.formatItalianDate(day.date),
                fontWeight = FontWeight.SemiBold,
                color = NavyPrimary
            )
            Text(
                text = "U: ${day.menCount} • D: ${day.womenCount} • A: ${day.otherCount}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${day.uniquePeople} pers. + ${day.bisCount} bis",
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
            )
            Text(
                text = "${day.totalPortions} porzioni tot.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
