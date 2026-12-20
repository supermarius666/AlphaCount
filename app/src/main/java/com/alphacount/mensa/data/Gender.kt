package com.alphacount.mensa.data

/**
 * Valori standardizzati per il campo `gender` della tabella `meals`.
 * Allineati alle specifiche CSV della Fase 2 (Machine Learning).
 */
enum class Gender(
    val dbValue: String,
    val label: String
) {
    UOMO(dbValue = "UOMO", label = "Uomo"),
    DONNA(dbValue = "DONNA", label = "Donna"),
    ALTRO(dbValue = "ALTRO", label = "Altro"),
    NON_SPECIFICATO(dbValue = "NON_SPECIFICATO", label = "Non specificato");

    companion object {
        val FIRST_MEAL_OPTIONS = listOf(UOMO, DONNA, ALTRO)

        fun fromDbValue(value: String): Gender {
            return entries.firstOrNull { it.dbValue.equals(value, ignoreCase = true) }
                ?: NON_SPECIFICATO
        }
    }
}
