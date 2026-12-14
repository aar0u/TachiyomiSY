package eu.kanade.tachiyomi.ui.reader.viewer.webgpu

import ca.mpreg.webgpuviewer.viewer.ImageViewerState
import eu.kanade.tachiyomi.ui.reader.setting.ReaderPreferences
import eu.kanade.tachiyomi.ui.reader.setting.einkGammaFactor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** SY-specific file */
internal fun ImageViewerState.bindEinkDarkening(preferences: ReaderPreferences, scope: CoroutineScope) {
    // The first frame must not wait for the settings collector to install the saved LUT.
    val initialGamma = activeGamma(preferences.einkDarkening.get(), preferences.einkGamma.get())
    imageLut = initialGamma.takeUnless { it == 1f }?.let(::einkDarkeningLut)

    scope.launch {
        var appliedGamma = initialGamma
        combine(preferences.einkDarkening.changes(), preferences.einkGamma.changes(), ::activeGamma)
            .distinctUntilChanged()
            .collectLatest { gamma ->
                if (gamma == appliedGamma) return@collectLatest
                imageLut = if (gamma == 1f) {
                    null
                } else {
                    withContext(Dispatchers.Default) { einkDarkeningLut(gamma) }
                }
                appliedGamma = gamma
            }
    }
}

private fun activeGamma(enabled: Boolean, tenths: Int): Float = if (enabled) einkGammaFactor(tenths) else 1f
