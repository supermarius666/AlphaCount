package com.alphacount.mensa.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alphacount.mensa.data.DailySummaryStats
import com.alphacount.mensa.data.Gender
import com.alphacount.mensa.ui.MensaUiState
import com.alphacount.mensa.ui.RegistrationFeedback
import com.alphacount.mensa.ui.assets.CustomUiAssetImage
import com.alphacount.mensa.ui.assets.CustomUiAssets
import com.alphacount.mensa.ui.theme.BisButtonBg
import com.alphacount.mensa.ui.theme.BisButtonFg
import com.alphacount.mensa.ui.theme.BisCardBg
import com.alphacount.mensa.ui.theme.BisCardBorder
import com.alphacount.mensa.ui.theme.DeliveredGreen
import com.alphacount.mensa.ui.theme.DeliveredGreenBg
import com.alphacount.mensa.ui.theme.ManButtonBg
import com.alphacount.mensa.ui.theme.ManButtonFg
import com.alphacount.mensa.ui.theme.NavyOnPrimary
import com.alphacount.mensa.ui.theme.NavyPrimary
import com.alphacount.mensa.ui.theme.OtherButtonBg
import com.alphacount.mensa.ui.theme.OtherButtonFg
import com.alphacount.mensa.ui.theme.SurfaceWhite
import com.alphacount.mensa.ui.theme.WomanButtonBg
import com.alphacount.mensa.ui.theme.WomanButtonFg

@Composable
fun RegistrationScreen(
    uiState: MensaUiState,
    onTempNameChange: (String) -> Unit,
    onClearTempName: () -> Unit,
    onRegisterFirstMeal: (Gender) -> Unit,
    onRegisterBis: () -> Unit,
    onUndoLastRegistration: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Intestazione con logo custom `ui_app_logo.png` e data odierna
        HeaderBrandRow(formattedDate = uiState.todayFormattedLabel)

        // Dashboard contatori ben visibili in alto
        LiveCountersCard(stats = uiState.todayStats)

        // Banner di feedback immediato dopo il tap + pulsante Annulla anti-errore
        AnimatedVisibility(visible = uiState.lastFeedback != null) {
            uiState.lastFeedback?.let { feedback ->
                QuickFeedbackBanner(
                    feedback = feedback,
                    onUndo = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onUndoLastRegistration()
                    }
                )
            }
        }

        // Box principale Registrazione Primo Pasto (Input nome + 3 pulsanti grandi One-Tap)
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Nuovo Pasto #${uiState.todayStats.uniquePeople + 1}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Salvataggio 1-Tap",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedTextField(
                    value = uiState.tempNameInput,
                    onValueChange = onTempNameChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    label = { Text("Nome per chiamata (es. Marco o Marco R.)") },
                    placeholder = { Text("Opzionale — solo uso giornaliero") },
                    trailingIcon = {
                        if (uiState.tempNameInput.isNotEmpty()) {
                            IconButton(onClick = onClearTempName) {
                                Icon(
                                    imageVector = Icons.Filled.Clear,
                                    contentDescription = "Svuota nome"
                                )
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { focusManager.clearFocus() }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NavyPrimary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                // Tre pulsanti grandi, ben distanziati e ad altissimo contrasto
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OneTapGenderButton(
                        label = "Uomo",
                        assetFileName = CustomUiAssets.BTN_UOMO,
                        fallbackIcon = Icons.Filled.Person,
                        backgroundColor = ManButtonBg,
                        contentColor = ManButtonFg,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            focusManager.clearFocus()
                            onRegisterFirstMeal(Gender.UOMO)
                        },
                        modifier = Modifier.weight(1f)
                    )

                    OneTapGenderButton(
                        label = "Donna",
                        assetFileName = CustomUiAssets.BTN_DONNA,
                        fallbackIcon = Icons.Filled.Person,
                        backgroundColor = WomanButtonBg,
                        contentColor = WomanButtonFg,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            focusManager.clearFocus()
                            onRegisterFirstMeal(Gender.DONNA)
                        },
                        modifier = Modifier.weight(1f)
                    )

                    OneTapGenderButton(
                        label = "Altro",
                        assetFileName = CustomUiAssets.BTN_ALTRO,
                        fallbackIcon = Icons.Filled.Group,
                        backgroundColor = OtherButtonBg,
                        contentColor = OtherButtonFg,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            focusManager.clearFocus()
                            onRegisterFirstMeal(Gender.ALTRO)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Sezione ben separata per evitare tocchi accidentali sul pulsante +1 Bis
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = BisCardBg),
            border = BorderStroke(1.5.dp, BisCardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Erogazione Bis",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = BisButtonBg
                        )
                        Text(
                            text = "Usare per le seconde porzioni dopo il primo giro",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onRegisterBis()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BisButtonBg,
                        contentColor = BisButtonFg
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp)
                ) {
                    CustomUiAssetImage(
                        fileName = CustomUiAssets.BTN_BIS,
                        contentDescription = "+1 Bis",
                        fallbackIcon = Icons.Filled.Add,
                        fallbackTint = BisButtonFg,
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "+1 Bis",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "(oggi: ${uiState.todayStats.bisCount})",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderBrandRow(formattedDate: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CustomUiAssetImage(
            fileName = CustomUiAssets.APP_LOGO,
            contentDescription = "Logo Mensa",
            fallbackIcon = Icons.Filled.Restaurant,
            fallbackTint = NavyPrimary,
            modifier = Modifier.size(48.dp)
        )
        Column {
            Text(
                text = "Mensa Solidale",
                style = MaterialTheme.typography.titleLarge,
                color = NavyPrimary
            )
            Text(
                text = formattedDate,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun LiveCountersCard(stats: DailySummaryStats) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = NavyPrimary),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                CounterMetricItem(
                    title = "Persone oggi",
                    value = stats.uniquePeople.toString(),
                    highlight = true,
                    modifier = Modifier.weight(1f)
                )
                CounterMetricItem(
                    title = "Bis erogati",
                    value = stats.bisCount.toString(),
                    highlight = false,
                    modifier = Modifier.weight(1f)
                )
                CounterMetricItem(
                    title = "Totale porzioni",
                    value = stats.totalPortions.toString(),
                    highlight = false,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = NavyOnPrimary.copy(alpha = 0.2f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Text(
                    text = "Uomini: ${stats.menCount}",
                    color = NavyOnPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Text(
                    text = "•",
                    color = NavyOnPrimary.copy(alpha = 0.6f),
                    fontSize = 14.sp
                )
                Text(
                    text = "Donne: ${stats.womenCount}",
                    color = NavyOnPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Text(
                    text = "•",
                    color = NavyOnPrimary.copy(alpha = 0.6f),
                    fontSize = 14.sp
                )
                Text(
                    text = "Altro: ${stats.otherCount}",
                    color = NavyOnPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun CounterMetricItem(
    title: String,
    value: String,
    highlight: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = if (highlight) 34.sp else 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (highlight) Color(0xFFFDB022) else NavyOnPrimary,
            textAlign = TextAlign.Center
        )
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = NavyOnPrimary.copy(alpha = 0.9f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun OneTapGenderButton(
    label: String,
    assetFileName: String,
    fallbackIcon: ImageVector,
    backgroundColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(116.dp),
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = contentColor
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 4.dp,
            pressedElevation = 1.dp
        )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CustomUiAssetImage(
                fileName = assetFileName,
                contentDescription = label,
                fallbackIcon = fallbackIcon,
                fallbackTint = contentColor,
                modifier = Modifier.size(46.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun QuickFeedbackBanner(
    feedback: RegistrationFeedback,
    onUndo: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DeliveredGreenBg),
        border = BorderStroke(1.5.dp, DeliveredGreen),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = feedback.message,
                color = DeliveredGreen,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onUndo) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Undo,
                    contentDescription = "Annulla",
                    tint = DeliveredGreen,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Annulla",
                    color = DeliveredGreen,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}
