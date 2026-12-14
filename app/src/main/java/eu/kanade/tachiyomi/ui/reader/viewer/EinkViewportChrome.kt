package eu.kanade.tachiyomi.ui.reader.viewer

import android.content.Context
import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import eu.kanade.tachiyomi.ui.reader.setting.einkGammaFactor
import mihon.app.di.appGraph
import tachiyomi.presentation.core.util.collectAsState

/** SY-specific file */
@Composable
internal fun EinkViewportThemedContent(context: Context, content: @Composable () -> Unit) {
    ReaderThemedContent(context) {
        val gamma = viewportGamma(context)
        if (gamma == 1f) {
            content()
        } else {
            // The viewport shader also covers these controls, so pre-compensate their theme colors.
            val colors = MaterialTheme.colorScheme
            MaterialTheme(
                colorScheme = colors.copy(
                    primary = colors.primary.preCompensateTone(gamma),
                    onPrimary = colors.onPrimary.preCompensateTone(gamma),
                    onBackground = colors.onBackground.preCompensateTone(gamma),
                ),
                content = content,
            )
        }
    }
}

@Composable
private fun viewportGamma(context: Context): Float {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return 1f
    val preferences = context.appGraph.readerPreferences
    val enabled by preferences.einkDarkening.collectAsState()
    if (!enabled) return 1f
    val gammaTenths by preferences.einkGamma.collectAsState()
    return einkGammaFactor(gammaTenths)
}

private fun Color.preCompensateTone(gamma: Float): Color {
    val scale = einkToneScale(maxOf(red, green, blue), gamma, inverse = true)
    return copy(
        red = (red * scale).coerceIn(0f, 1f),
        green = (green * scale).coerceIn(0f, 1f),
        blue = (blue * scale).coerceIn(0f, 1f),
    )
}
