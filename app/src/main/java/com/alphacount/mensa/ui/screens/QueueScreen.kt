package com.alphacount.mensa.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alphacount.mensa.data.Gender
import com.alphacount.mensa.data.MealEntity
import com.alphacount.mensa.ui.MensaUiState
import com.alphacount.mensa.ui.QueueFilter
import com.alphacount.mensa.ui.assets.CustomUiAssetImage
import com.alphacount.mensa.ui.assets.CustomUiAssets
import com.alphacount.mensa.ui.theme.DeliveredGreen
import com.alphacount.mensa.ui.theme.DeliveredGreenBg
import com.alphacount.mensa.ui.theme.NavyOnPrimary
import com.alphacount.mensa.ui.theme.NavyPrimary
import com.alphacount.mensa.ui.theme.PendingAmber
import com.alphacount.mensa.ui.theme.PendingAmberBg
import com.alphacount.mensa.ui.theme.SurfaceWhite

@Composable
fun QueueScreen(
    uiState: MensaUiState,
    onFilterChange: (QueueFilter) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleDelivered: (MealEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Coda Consegna Pasti (${uiState.todayFormattedLabel})",
            style = MaterialTheme.typography.titleLarge,
            color = NavyPrimary
        )

        // Filtri rapidi: In attesa / Consegnati / Tutti
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QueueFilterChip(
                selected = uiState.queueFilter == QueueFilter.WAITING,
                label = "In attesa (${uiState.waitingCount})",
                onClick = { onFilterChange(QueueFilter.WAITING) }
            )
            QueueFilterChip(
                selected = uiState.queueFilter == QueueFilter.DELIVERED,
                label = "Consegnati (${uiState.deliveredCount})",
                onClick = { onFilterChange(QueueFilter.DELIVERED) }
            )
            QueueFilterChip(
                selected = uiState.queueFilter == QueueFilter.ALL,
                label = "Tutti (${uiState.todayFirstMeals.size})",
                onClick = { onFilterChange(QueueFilter.ALL) }
            )
        }

        // Ricerca rapida per #Numero o Nome
        OutlinedTextField(
            value = uiState.queueSearchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            placeholder = { Text("Cerca per #numero o nome...") },
            leadingIcon = {
                Icon(imageVector = Icons.Filled.Search, contentDescription = null)
            },
            trailingIcon = {
                if (uiState.queueSearchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(imageVector = Icons.Filled.Clear, contentDescription = "Pulisci ricerca")
                    }
                }
            }
        )

        if (uiState.filteredQueueMeals.isEmpty()) {
            EmptyQueuePlaceholder(filter = uiState.queueFilter, hasSearch = uiState.queueSearchQuery.isNotBlank())
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = uiState.filteredQueueMeals,
                    key = { meal -> meal.id }
                ) { meal ->
                    QueueMealRow(
                        meal = meal,
                        onToggle = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleDelivered(meal)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun QueueFilterChip(
    selected: Boolean,
    label: String,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = NavyPrimary,
            selectedLabelColor = NavyOnPrimary
        )
    )
}

@Composable
private fun QueueMealRow(
    meal: MealEntity,
    onToggle: () -> Unit
) {
    val isDelivered = meal.isDelivered
    val cardBg = if (isDelivered) DeliveredGreenBg else SurfaceWhite
    val borderColor = if (isDelivered) DeliveredGreen.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline
    val genderLabel = Gender.fromDbValue(meal.gender).label

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.5.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDelivered) 0.dp else 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Badge grande #Numero progressivo giornaliero
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDelivered) DeliveredGreen else NavyPrimary)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "#${meal.dailyNumber}",
                    color = NavyOnPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            // Nome chiamata + orario e genere
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (meal.tempName.isNotBlank()) {
                    Text(
                        text = meal.tempName,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        textDecoration = if (isDelivered) TextDecoration.LineThrough else TextDecoration.None,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = "Senza nome",
                        fontSize = 17.sp,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ore ${meal.time.take(5)} • $genderLabel",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isDelivered) DeliveredGreenBg else PendingAmberBg)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (isDelivered) "Consegnato" else "In attesa",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDelivered) DeliveredGreen else PendingAmber
                        )
                    }
                }
            }

            // Icona custom `ui_ic_delivered.png` quando consegnato + Checkbox accessibile
            if (isDelivered) {
                CustomUiAssetImage(
                    fileName = CustomUiAssets.IC_DELIVERED,
                    contentDescription = "Pasto consegnato",
                    fallbackIcon = Icons.Filled.CheckCircle,
                    fallbackTint = DeliveredGreen,
                    modifier = Modifier.size(34.dp)
                )
            } else {
                Checkbox(
                    checked = false,
                    onCheckedChange = { onToggle() },
                    colors = CheckboxDefaults.colors(
                        uncheckedColor = NavyPrimary,
                        checkedColor = DeliveredGreen
                    )
                )
            }
        }
    }
}

@Composable
private fun EmptyQueuePlaceholder(
    filter: QueueFilter,
    hasSearch: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        val message = when {
            hasSearch -> "Nessun pasto trovato per i criteri di ricerca."
            filter == QueueFilter.WAITING -> "Nessun pasto in attesa di consegna."
            filter == QueueFilter.DELIVERED -> "Ancora nessun pasto segnato come consegnato oggi."
            else -> "Nessun primo pasto registrato nella giornata odierna."
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Filled.RadioButtonUnchecked,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
