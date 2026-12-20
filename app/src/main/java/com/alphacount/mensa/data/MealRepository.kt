package com.alphacount.mensa.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class MealRepository(
    private val database: AppDatabase
) {
    private val mealDao: MealDao = database.mealDao()

    fun todayDateString(): String = LocalDate.now().format(DATE_FORMATTER)

    fun observeFirstMealsForDate(date: String): Flow<List<MealEntity>> {
        return mealDao.observeFirstMealsForDate(date)
    }

    fun observeAllDailySummaries(): Flow<List<DailySummaryStats>> {
        return mealDao.observeAllDailySummaries()
    }

    fun observePastNamedMealsCount(todayDate: String): Flow<Int> {
        return mealDao.observePastNamedMealsCount(todayDate)
    }

    /**
     * Registra un primo pasto in un'unica transazione atomica SQLite:
     * calcola il progressivo giornaliero (`MAX(dailyNumber) + 1` per la data corrente)
     * e salva immediatamente il record (`isBis = false`, `isDelivered = false`).
     */
    suspend fun registerFirstMeal(
        tempName: String,
        gender: Gender
    ): MealEntity {
        return database.withTransaction {
            val now = LocalDateTime.now()
            val dateStr = now.format(DATE_FORMATTER)
            val timeStr = now.format(TIME_FORMATTER)
            val nextDailyNumber = mealDao.getMaxDailyNumberForDate(dateStr) + 1

            val meal = MealEntity(
                dailyNumber = nextDailyNumber,
                date = dateStr,
                time = timeStr,
                tempName = tempName.trim(),
                gender = gender.dbValue,
                isBis = false,
                isDelivered = false
            )
            val insertedId = mealDao.insertMeal(meal)
            meal.copy(id = insertedId)
        }
    }

    /**
     * Registra istantaneamente un `+1 Bis` (`dailyNumber = 0`, `isBis = true`,
     * `isDelivered = true`, `gender = NON_SPECIFICATO`, `tempName = ""`).
     */
    suspend fun registerQuickBis(): MealEntity {
        val now = LocalDateTime.now()
        val meal = MealEntity(
            dailyNumber = 0,
            date = now.format(DATE_FORMATTER),
            time = now.format(TIME_FORMATTER),
            tempName = "",
            gender = Gender.NON_SPECIFICATO.dbValue,
            isBis = true,
            isDelivered = true
        )
        val insertedId = mealDao.insertMeal(meal)
        return meal.copy(id = insertedId)
    }

    suspend fun setMealDelivered(mealId: Long, delivered: Boolean) {
        mealDao.setMealDelivered(mealId = mealId, delivered = delivered)
    }

    suspend fun deleteMealById(mealId: Long) {
        mealDao.deleteMealById(mealId)
    }

    suspend fun clearPastTempNames(todayDate: String = todayDateString()): Int {
        return mealDao.clearPastTempNames(todayDate)
    }

    /**
     * Genera il contenuto CSV anonimo e restituisce `(contenutoCsv, numeroRigheEsportate)`.
     * Se [onlyDate] è valorizzato esporta solo quella giornata, altrimenti tutto lo storico.
     */
    suspend fun exportCsvData(onlyDate: String? = null): Pair<String, Int> {
        val rows = if (onlyDate.isNullOrBlank()) {
            mealDao.getAllMealsForCsvExport()
        } else {
            mealDao.getMealsForDateCsvExport(onlyDate)
        }
        return CsvExporter.formatCsv(rows) to rows.size
    }

    companion object {
        val DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")
    }
}
