package com.alphacount.mensa.ui.assets

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext

/**
 * Punto centrale di configurazione per tutti gli asset grafici sostituibili dall'utente.
 *
 * Per personalizzare la grafica dell'app senza toccare il codice Kotlin, basta sostituire
 * i file PNG omonimi nella cartella:
 * `app/src/main/assets/custom_ui/`
 */
object CustomUiAssets {
    const val FOLDER = "custom_ui"

    const val APP_LOGO = "ui_app_logo.png"
    const val BG_MAIN = "ui_bg_main.png"
    const val BTN_UOMO = "ui_btn_uomo.png"
    const val BTN_DONNA = "ui_btn_donna.png"
    const val BTN_ALTRO = "ui_btn_altro.png"
    const val BTN_BIS = "ui_btn_bis.png"
    const val IC_EXPORT_CSV = "ui_ic_export_csv.png"
    const val IC_DELIVERED = "ui_ic_delivered.png"

    data class CachedAsset(
        val imageBitmap: ImageBitmap?,
        val hasVisiblePixels: Boolean
    )

    private val cache = object : LruCache<String, CachedAsset>(16) {}
    private val missingAssets = HashSet<String>()

    fun loadAsset(context: Context, fileName: String): CachedAsset {
        synchronized(cache) {
            cache.get(fileName)?.let { return it }
            if (missingAssets.contains(fileName)) {
                return CachedAsset(imageBitmap = null, hasVisiblePixels = false)
            }
        }

        val assetPath = "$FOLDER/$fileName"
        val decoded: Bitmap? = try {
            context.assets.open(assetPath).use { inputStream ->
                BitmapFactory.decodeStream(inputStream)
            }
        } catch (_: Exception) {
            null
        }

        val result = if (decoded != null) {
            val visible = hasAnyNonTransparentPixel(decoded)
            CachedAsset(
                imageBitmap = decoded.asImageBitmap(),
                hasVisiblePixels = visible
            )
        } else {
            CachedAsset(imageBitmap = null, hasVisiblePixels = false)
        }

        synchronized(cache) {
            if (decoded != null) {
                cache.put(fileName, result)
            } else {
                missingAssets.add(fileName)
            }
        }
        return result
    }

    /**
     * Verifica campionata rapida per capire se un PNG (es. `ui_bg_main.png` di default)
     * è interamente trasparente oppure contiene una grafica effettiva da disegnare.
     */
    private fun hasAnyNonTransparentPixel(bitmap: Bitmap): Boolean {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= 0 || height <= 0) return false

        val stepX = (width / 16).coerceAtLeast(1)
        val stepY = (height / 16).coerceAtLeast(1)
        var y = 0
        while (y < height) {
            var x = 0
            while (x < width) {
                val alpha = (bitmap.getPixel(x, y) ushr 24) and 0xFF
                if (alpha > 4) return true
                x += stepX
            }
            y += stepY
        }
        return false
    }
}

/**
 * Mostra un asset PNG dalla cartella `assets/custom_ui/` preservandone tutti i colori originali
 * e il canale alpha (nessun tint forzato). Se il file venisse rimosso o corrotto, mostra
 * automaticamente l'icona vettoriale [fallbackIcon] senza errori a runtime.
 */
@Composable
fun CustomUiAssetImage(
    fileName: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    fallbackIcon: ImageVector? = null,
    fallbackTint: Color = LocalContentColor.current,
    contentScale: ContentScale = ContentScale.Fit
) {
    val context = LocalContext.current
    val asset = remember(fileName) {
        CustomUiAssets.loadAsset(context, fileName)
    }

    if (asset.imageBitmap != null && asset.hasVisiblePixels) {
        Image(
            bitmap = asset.imageBitmap,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    } else if (fallbackIcon != null) {
        Icon(
            imageVector = fallbackIcon,
            contentDescription = contentDescription,
            modifier = modifier,
            tint = fallbackTint
        )
    }
}

/**
 * Contenitore radice che disegna automaticamente `ui_bg_main.png` come sfondo a schermo intero
 * non appena il file placeholder trasparente viene sostituito con un'immagine visibile.
 */
@Composable
fun CustomBackgroundContainer(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val bgAsset = remember {
        CustomUiAssets.loadAsset(context, CustomUiAssets.BG_MAIN)
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (bgAsset.imageBitmap != null && bgAsset.hasVisiblePixels) {
            Image(
                bitmap = bgAsset.imageBitmap,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
        content()
    }
}
