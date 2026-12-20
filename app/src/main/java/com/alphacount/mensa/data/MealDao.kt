package com.alphacount.mensa.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MealDao {

    @Insert
    suspend fun insertMeal(meal: MealEntity): Long

    @Query("DELETE FROM meals WHERE id = :mealId")
    suspend fun deleteMealById(mealId: Long)

    @Query("SELECT COALESCE(MAX(dailyNumber), 0) FROM meals WHERE date = :date AND isBis = 0")
    suspend fun getMaxDailyNumberForDate(date: String): Int

    @Query(
        """
        SELECT * FROM meals
        WHERE date = :date AND isBis = 0
        ORDER BY dailyNumber ASC, id ASC
        """
    )
    fun observeFirstMealsForDate(date: String): Flow<List<MealEntity>>

    @Query("UPDATE meals SET isDelivered = :delivered WHERE id = :mealId")
    suspend fun setMealDelivered(mealId: Long, delivered: Boolean)

    @Query(
        """
        SELECT
            date AS date,
            COALESCE(SUM(CASE WHEN isBis = 0 THEN 1 ELSE 0 END), 0) AS uniquePeople,
            COALESCE(SUM(CASE WHEN isBis = 1 THEN 1 ELSE 0 END), 0) AS bisCount,
            COUNT(*) AS totalPortions,
            COALESCE(SUM(CASE WHEN isBis = 0 AND gender = 'UOMO' THEN 1 ELSE 0 END), 0) AS menCount,
            COALESCE(SUM(CASE WHEN isBis = 0 AND gender = 'DONNA' THEN 1 ELSE 0 END), 0) AS womenCount,
            COALESCE(SUM(CASE WHEN isBis = 0 AND gender = 'ALTRO' THEN 1 ELSE 0 END), 0) AS otherCount,
            COALESCE(SUM(CASE WHEN isBis = 0 AND isDelivered = 0 THEN 1 ELSE 0 END), 0) AS pendingDeliveries
        FROM meals
        GROUP BY date
        ORDER BY date DESC
        """
    )
    fun observeAllDailySummaries(): Flow<List<DailySummaryStats>>

    /**
     * Estrazione completa per export CSV anonimo (esclude strutturalmente `tempName`).
     */
    @Query(
        """
        SELECT date, time, gender, isBis
        FROM meals
        ORDER BY date ASC, time ASC, id ASC
        """
    )
    suspend fun getAllMealsForCsvExport(): List<MealCsvRow>

    /**
     * Estrazione singola giornata per export CSV anonimo (esclude strutturalmente `tempName`).
     */
    @Query(
        """
        SELECT date, time, gender, isBis
        FROM meals
        WHERE date = :date
        ORDER BY time ASC, id ASC
        """
    )
    suspend fun getMealsForDateCsvExport(date: String): List<MealCsvRow>

    @Query("SELECT COUNT(*) FROM meals WHERE date < :todayDate AND tempName != ''")
    fun observePastNamedMealsCount(todayDate: String): Flow<Int>

    @Query("UPDATE meals SET tempName = '' WHERE date < :todayDate AND tempName != ''")
    suspend fun clearPastTempNames(todayDate: String): Int
}
