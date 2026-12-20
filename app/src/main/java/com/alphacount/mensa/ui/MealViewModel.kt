package com.alphacount.mensa.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.alphacount.mensa.data.CsvExporter
import com.alphacount.mensa.data.DailySummaryStats
import com.alphacount.mensa.data.Gender
import com.alphacount.mensa.data.MealEntity
import com.alphacount.mensa.data.MealRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class QueueFilter(val label: String) {
    WAITING("In attesa"),
    DELIVERED("Consegnati"),
    ALL("Tutti")
}

data class RegistrationFeedback(
    val mealId: Long,
    val message: String,
    val isBis: Boolean,
    val timestampMillis: Long = System.currentTimeMillis()
)

data class HistoricalTotals(
    val totalDays: Int = 0,
    val totalUniquePeople: Int = 0,
    val totalBis: Int = 0,
    val totalPortions: Int = 0,
    val totalMen: Int = 0,
    val totalWomen: Int = 0,
    val totalOther: Int = 0
) {
    val avgPeoplePerDay: Float
        get() = if (totalDays > 0) totalUniquePeople.toFloat() / totalDays else 0f
}

data class MensaUiState(
    val todayDate: String = "",
    val todayFormattedLabel: String = "",
    val todayStats: DailySummaryStats = emptyStats(""),
    val tempNameInput: String = "",
    val lastFeedback: RegistrationFeedback? = null,
    val queueFilter: QueueFilter = QueueFilter.WAITING,
    val queueSearchQuery: String = "",
    val todayFirstMeals: List<MealEntity> = emptyList(),
    val filteredQueueMeals: List<MealEntity> = emptyList(),
    val waitingCount: Int = 0,
    val deliveredCount: Int = 0,
    val allDailySummaries: List<DailySummaryStats> = emptyList(),
    val historicalTotals: HistoricalTotals = HistoricalTotals(),
    val pastNamedMealsCount: Int = 0,
    val exportOnlyToday: Boolean = false,
    val statusBannerMessage: String? = null
)

private fun emptyStats(date: String) = DailySummaryStats(
    date = date,
    uniquePeople = 0,
    bisCount = 0,
    totalPortions = 0,
    menCount = 0,
    womenCount = 0,
    otherCount = 0,
    pendingDeliveries = 0
)

private data class LocalFormState(
    val tempNameInput: String = "",
    val lastFeedback: RegistrationFeedback? = null,
    val queueFilter: QueueFilter = QueueFilter.WAITING,
    val queueSearchQuery: String = "",
    val exportOnlyToday: Boolean = false,
    val statusBannerMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class MealViewModel(
    private val repository: MealRepository
) : ViewModel() {

    private val todayDateFlow = MutableStateFlow(repository.todayDateString())
    private val formStateFlow = MutableStateFlow(LocalFormState())

    private val todayFirstMealsFlow = todayDateFlow.flatMapLatest { date ->
        repository.observeFirstMealsForDate(date)
    }

    private val pastNamedCountFlow = todayDateFlow.flatMapLatest { date ->
        repository.observePastNamedMealsCount(date)
    }

    private val dailySummariesFlow = repository.observeAllDailySummaries()

    val uiState: StateFlow<MensaUiState> = combine(
        todayDateFlow,
        todayFirstMealsFlow,
        dailySummariesFlow,
        pastNamedCountFlow,
        formStateFlow
    ) { todayDate, firstMeals, allSummaries, pastNamedCount, form ->
        val todayStats = allSummaries.firstOrNull { it.date == todayDate } ?: emptyStats(todayDate)
        val waitingList = firstMeals.filter { !it.isDelivered }
        val deliveredList = firstMeals.filter { it.isDelivered }

        val baseQueue = when (form.queueFilter) {
            QueueFilter.WAITING -> waitingList.sortedBy { it.dailyNumber }
            QueueFilter.DELIVERED -> deliveredList.sortedByDescending { it.dailyNumber }
            QueueFilter.ALL -> firstMeals.sortedBy { it.dailyNumber }
        }

        val query = form.queueSearchQuery.trim()
        val filteredQueue = if (query.isEmpty()) {
            baseQueue
        } else {
            val cleanNumberQuery = query.removePrefix("#")
            baseQueue.filter { meal ->
                meal.dailyNumber.toString().contains(cleanNumberQuery) ||
                    meal.tempName.contains(query, ignoreCase = true)
            }
        }

        val historical = HistoricalTotals(
            totalDays = allSummaries.size,
            totalUniquePeople = allSummaries.sumOf { it.uniquePeople },
            totalBis = allSummaries.sumOf { it.bisCount },
            totalPortions = allSummaries.sumOf { it.totalPortions },
            totalMen = allSummaries.sumOf { it.menCount },
            totalWomen = allSummaries.sumOf { it.womenCount },
            totalOther = allSummaries.sumOf { it.otherCount }
        )

        MensaUiState(
            todayDate = todayDate,
            todayFormattedLabel = formatItalianDate(todayDate),
            todayStats = todayStats,
            tempNameInput = form.tempNameInput,
            lastFeedback = form.lastFeedback,
            queueFilter = form.queueFilter,
            queueSearchQuery = form.queueSearchQuery,
            todayFirstMeals = firstMeals,
            filteredQueueMeals = filteredQueue,
            waitingCount = waitingList.size,
            deliveredCount = deliveredList.size,
            allDailySummaries = allSummaries,
            historicalTotals = historical,
            pastNamedMealsCount = pastNamedCount,
            exportOnlyToday = form.exportOnlyToday,
            statusBannerMessage = form.statusBannerMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MensaUiState(
            todayDate = todayDateFlow.value,
            todayFormattedLabel = formatItalianDate(todayDateFlow.value)
        )
    )

    fun refreshDateIfChanged() {
        val current = repository.todayDateString()
        if (todayDateFlow.value != current) {
            todayDateFlow.value = current
        }
    }

    fun onTempNameChange(newValue: String) {
        formStateFlow.update { it.copy(tempNameInput = newValue) }
    }

    fun clearTempNameInput() {
        formStateFlow.update { it.copy(tempNameInput = "") }
    }

    /**
     * Azione One-Tap: pulisce istantaneamente il campo testo, salva il record nel DB Room
     * con numero progressivo giornaliero e aggiorna il banner di feedback rapido.
     */
    fun registerFirstMealOneTap(gender: Gender) {
        refreshDateIfChanged()
        val capturedName = formStateFlow.value.tempNameInput.trim()
        formStateFlow.update { it.copy(tempNameInput = "", statusBannerMessage = null) }

        viewModelScope.launch {
            val saved = repository.registerFirstMeal(
                tempName = capturedName,
                gender = gender
            )
            val feedbackText = if (saved.tempName.isNotBlank()) {
                "Registrato #${saved.dailyNumber} - ${saved.tempName}"
            } else {
                "Registrato #${saved.dailyNumber} (${gender.label})"
            }
            formStateFlow.update {
                it.copy(
                    lastFeedback = RegistrationFeedback(
                        mealId = saved.id,
                        message = feedbackText,
                        isBis = false
                    )
                )
            }
        }
    }

    /**
     * Azione rapida `+1 Bis` (`isBis = true`, `isDelivered = true`, `gender = NON_SPECIFICATO`).
     */
    fun registerBisOneTap() {
        refreshDateIfChanged()
        formStateFlow.update { it.copy(statusBannerMessage = null) }

        viewModelScope.launch {
            val saved = repository.registerQuickBis()
            formStateFlow.update {
                it.copy(
                    lastFeedback = RegistrationFeedback(
                        mealId = saved.id,
                        message = "Registrato +1 Bis (ore ${saved.time.take(5)})",
                        isBis = true
                    )
                )
            }
        }
    }

    fun undoLastRegistration() {
        val last = formStateFlow.value.lastFeedback ?: return
        viewModelScope.launch {
            repository.deleteMealById(last.mealId)
            formStateFlow.update {
                it.copy(
                    lastFeedback = null,
                    statusBannerMessage = "Annullata ultima registrazione: ${last.message}"
                )
            }
        }
    }

    fun dismissStatusBanner() {
        formStateFlow.update { it.copy(statusBannerMessage = null) }
    }

    fun setQueueFilter(filter: QueueFilter) {
        formStateFlow.update { it.copy(queueFilter = filter) }
    }

    fun setQueueSearchQuery(query: String) {
        formStateFlow.update { it.copy(queueSearchQuery = query) }
    }

    fun toggleMealDelivered(meal: MealEntity) {
        viewModelScope.launch {
            repository.setMealDelivered(mealId = meal.id, delivered = !meal.isDelivered)
        }
    }

    fun setExportOnlyToday(onlyToday: Boolean) {
        formStateFlow.update { it.copy(exportOnlyToday = onlyToday) }
    }

    fun suggestedCsvFileName(): String {
        val state = uiState.value
        return if (state.exportOnlyToday) {
            "mensa_presenze_${state.todayDate}.csv"
        } else {
            "mensa_presenze_storico_fino_${state.todayDate}.csv"
        }
    }

    fun saveCsvToUri(context: Context, targetUri: Uri) {
        val onlyDate = if (formStateFlow.value.exportOnlyToday) todayDateFlow.value else null
        viewModelScope.launch {
            try {
                val (csvContent, rowCount) = repository.exportCsvData(onlyDate = onlyDate)
                CsvExporter.writeCsvToUri(context, targetUri, csvContent)
                formStateFlow.update {
                    it.copy(
                        statusBannerMessage = "CSV salvato con successo ($rowCount righe anonime esportate)."
                    )
                }
            } catch (e: Exception) {
                formStateFlow.update {
                    it.copy(
                        statusBannerMessage = "Errore durante il salvataggio CSV: ${e.localizedMessage ?: "errore I/O"}"
                    )
                }
            }
        }
    }

    fun shareCsv(context: Context, onChooserIntentReady: (Intent) -> Unit) {
        val onlyDate = if (formStateFlow.value.exportOnlyToday) todayDateFlow.value else null
        val fileName = suggestedCsvFileName()
        viewModelScope.launch {
            try {
                val (csvContent, rowCount) = repository.exportCsvData(onlyDate = onlyDate)
                if (rowCount == 0) {
                    formStateFlow.update {
                        it.copy(statusBannerMessage = "Nessun pasto registrato da esportare.")
                    }
                    return@launch
                }
                val chooser = CsvExporter.createShareCsvIntent(
                    context = context,
                    fileName = fileName,
                    csvContent = csvContent
                )
                onChooserIntentReady(chooser)
            } catch (e: Exception) {
                formStateFlow.update {
                    it.copy(
                        statusBannerMessage = "Errore preparazione CSV: ${e.localizedMessage ?: "errore I/O"}"
                    )
                }
            }
        }
    }

    fun clearPastTempNames() {
        val today = todayDateFlow.value
        viewModelScope.launch {
            val cleanedCount = repository.clearPastTempNames(today)
            formStateFlow.update {
                it.copy(
                    statusBannerMessage = "Privacy: rimossi i nomi da $cleanedCount pasti delle giornate passate."
                )
            }
        }
    }

    companion object {
        private val ITALIAN_DISPLAY_FORMATTER = DateTimeFormatter.ofPattern(
            "EEEE d MMMM yyyy",
            Locale.ITALIAN
        )

        fun formatItalianDate(isoDate: String): String {
            return try {
                val parsed = LocalDate.parse(isoDate, MealRepository.DATE_FORMATTER)
                parsed.format(ITALIAN_DISPLAY_FORMATTER)
                    .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ITALIAN) else it.toString() }
            } catch (_: Exception) {
                isoDate
            }
        }
    }
}

class MealViewModelFactory(
    private val repository: MealRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MealViewModel::class.java)) {
            return MealViewModel(repository) as T
        }
        throw IllegalArgumentException("ViewModel sconosciuto: ${modelClass.name}")
    }
}
