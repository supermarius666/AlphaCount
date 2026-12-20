package com.alphacount.mensa.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entità Room `meals` (Pasto) per la registrazione offline di primi pasti e bis.
 *
 * NOTA PRIVACY: [tempName] viene usato esclusivamente per chiamare l'ospite al momento
 * della consegna del vassoio e non viene mai estratto nelle query di esportazione CSV.
 */
@Entity(
    tableName = "meals",
    indices = [
        Index(value = ["date"]),
        Index(value = ["date", "isBis"])
    ]
)
data class MealEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,

    @ColumnInfo(name = "dailyNumber")
    val dailyNumber: Int,

    @ColumnInfo(name = "date")
    val date: String,

    @ColumnInfo(name = "time")
    val time: String,

    @ColumnInfo(name = "tempName")
    val tempName: String = "",

    @ColumnInfo(name = "gender")
    val gender: String,

    @ColumnInfo(name = "isBis")
    val isBis: Boolean = false,

    @ColumnInfo(name = "isDelivered")
    val isDelivered: Boolean = false
)

typealias Pasto = MealEntity

/**
 * Proiezione Privacy-by-Design per l'export CSV: il campo `tempName` non esiste
 * neppure nella struttura dati restituita da SQLite.
 */
data class MealCsvRow(
    @ColumnInfo(name = "date")
    val date: String,
    @ColumnInfo(name = "time")
    val time: String,
    @ColumnInfo(name = "gender")
    val gender: String,
    @ColumnInfo(name = "isBis")
    val isBis: Boolean
)

/**
 * Statistiche aggregate per singola giornata (`YYYY-MM-DD`).
 */
data class DailySummaryStats(
    @ColumnInfo(name = "date")
    val date: String,
    @ColumnInfo(name = "uniquePeople")
    val uniquePeople: Int,
    @ColumnInfo(name = "bisCount")
    val bisCount: Int,
    @ColumnInfo(name = "totalPortions")
    val totalPortions: Int,
    @ColumnInfo(name = "menCount")
    val menCount: Int,
    @ColumnInfo(name = "womenCount")
    val womenCount: Int,
    @ColumnInfo(name = "otherCount")
    val otherCount: Int,
    @ColumnInfo(name = "pendingDeliveries")
    val pendingDeliveries: Int
)
