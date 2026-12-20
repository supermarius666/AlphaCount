package com.alphacount.mensa.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class CsvExporterTest {

    @Test
    fun `formatCsv produce esattamente header e righe previste dalla specifica`() {
        val rows = listOf(
            MealCsvRow(
                date = "2026-12-20",
                time = "10:32:10",
                gender = Gender.UOMO.dbValue,
                isBis = false
            ),
            MealCsvRow(
                date = "2026-12-20",
                time = "10:33:05",
                gender = Gender.DONNA.dbValue,
                isBis = false
            ),
            MealCsvRow(
                date = "2026-12-20",
                time = "11:45:20",
                gender = Gender.NON_SPECIFICATO.dbValue,
                isBis = true
            )
        )

        val csv = CsvExporter.formatCsv(rows)

        val expected = """
            data,ora,genere,is_bis
            2026-12-20,10:32:10,UOMO,false
            2026-12-20,10:33:05,DONNA,false
            2026-12-20,11:45:20,NON_SPECIFICATO,true
        """.trimIndent() + "\n"

        assertEquals(expected, csv)
        assertFalse("Il CSV non deve mai contenere la colonna tempName", csv.contains("tempName"))
    }

    @Test
    fun `formatCsv su lista vuota restituisce solo intestazione`() {
        val csv = CsvExporter.formatCsv(emptyList())
        assertEquals("data,ora,genere,is_bis\n", csv)
    }

    @Test
    fun `Gender fromDbValue mappa correttamente valori noti e sconosciuti`() {
        assertEquals(Gender.UOMO, Gender.fromDbValue("UOMO"))
        assertEquals(Gender.DONNA, Gender.fromDbValue("donna"))
        assertEquals(Gender.ALTRO, Gender.fromDbValue("ALTRO"))
        assertEquals(Gender.NON_SPECIFICATO, Gender.fromDbValue("NON_SPECIFICATO"))
        assertEquals(Gender.NON_SPECIFICATO, Gender.fromDbValue("VALORE_IGNOTO"))
    }
}
