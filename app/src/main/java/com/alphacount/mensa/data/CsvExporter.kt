package com.alphacount.mensa.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

/**
 * Gestisce la serializzazione e l'esportazione anonima dei pasti in formato CSV.
 *
 * Formato garantito (Sezione 2.4):
 * ```
 * data,ora,genere,is_bis
 * 2026-12-20,10:32:10,UOMO,false
 * ```
 * Il campo `tempName` non è presente in [MealCsvRow] e non può mai finire nel CSV.
 */
object CsvExporter {

    const val CSV_HEADER = "data,ora,genere,is_bis"

    fun formatCsv(rows: List<MealCsvRow>): String {
        val builder = StringBuilder(rows.size * 36 + 32)
        builder.append(CSV_HEADER).append('\n')
        for (row in rows) {
            builder
                .append(sanitizeToken(row.date))
                .append(',')
                .append(sanitizeToken(row.time))
                .append(',')
                .append(sanitizeToken(row.gender))
                .append(',')
                .append(if (row.isBis) "true" else "false")
                .append('\n')
        }
        return builder.toString()
    }

    private fun sanitizeToken(raw: String): String {
        return raw.trim().replace(",", "").replace("\n", "").replace("\r", "")
    }

    suspend fun writeCsvToUri(
        context: Context,
        targetUri: Uri,
        csvContent: String
    ) = withContext(Dispatchers.IO) {
        val outputStream = context.contentResolver.openOutputStream(targetUri, "wt")
            ?: context.contentResolver.openOutputStream(targetUri)
            ?: throw IOException("Impossibile aprire il file di destinazione per la scrittura.")

        outputStream.bufferedWriter(Charsets.UTF_8).use { writer ->
            writer.write(csvContent)
            writer.flush()
        }
    }

    suspend fun createShareCsvIntent(
        context: Context,
        fileName: String,
        csvContent: String
    ): Intent = withContext(Dispatchers.IO) {
        val exportDir = File(context.cacheDir, "exports").apply {
            if (!exists()) mkdirs()
        }
        // Rimuove eventuali export temporanei precedenti dalla cache
        exportDir.listFiles()?.forEach { oldFile ->
            if (oldFile.isFile && oldFile.name != fileName) {
                oldFile.delete()
            }
        }

        val csvFile = File(exportDir, fileName)
        csvFile.writeText(csvContent, Charsets.UTF_8)

        val contentUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            csvFile
        )

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, contentUri)
            putExtra(Intent.EXTRA_SUBJECT, "Export Presenze Mensa ($fileName)")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        Intent.createChooser(sendIntent, "Esporta / Condividi CSV")
    }
}
