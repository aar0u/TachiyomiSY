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
import kotlin.math.pow

/** SY-specific file */
@Composable
internal fun EinkViewportThemedContent(context: Context, content: @Composable () -> Unit) {
    ReaderThemedContent(context) {
        val gamma = viewportGamma(context)
        if (gamma == 1f) {
            content()
        } else {
            // The viewport shader also covers these controls, so undo its gamma in their theme colors first.
            val inverse = 1f / gamma
            val colors = MaterialTheme.colorScheme
            MaterialTheme(
                colorScheme = colors.copy(
                    primary = colors.primary.withGamma(inverse),
                    onPrimary = colors.onPrimary.withGamma(inverse),
                    onBackground = colors.onBackground.withGamma(inverse),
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

private fun Color.withGamma(gamma: Float): Color = copy(
    red = red.coerceIn(0f, 1f).pow(gamma),
    green = green.coerceIn(0f, 1f).pow(gamma),
    blue = blue.coerceIn(0f, 1f).pow(gamma),
)
