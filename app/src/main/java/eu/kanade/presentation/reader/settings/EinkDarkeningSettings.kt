package eu.kanade.presentation.reader.settings

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import eu.kanade.tachiyomi.ui.reader.setting.ReaderSettingsViewModel
import eu.kanade.tachiyomi.ui.reader.setting.einkGammaFactor
import eu.kanade.tachiyomi.ui.reader.setting.einkGammaTenthsRange
import eu.kanade.tachiyomi.ui.reader.setting.einkLineStrengthRange
import tachiyomi.i18n.sy.SYMR
import tachiyomi.presentation.core.components.CheckboxItem
import tachiyomi.presentation.core.components.SliderItem
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState

/** SY-specific file */
@Composable
internal fun EinkDarkeningSettings(viewModel: ReaderSettingsViewModel) {
    val isWebGpu by viewModel.isWebGpu.collectAsState()
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU && !isWebGpu) return

    val preferences = viewModel.preferences
    val enabled by preferences.einkDarkening.collectAsState()
    CheckboxItem(
        label = stringResource(SYMR.strings.pref_eink_darkening),
        pref = preferences.einkDarkening,
    )
    if (!enabled) return

    val gamma by preferences.einkGamma.collectAsState()
    SliderItem(
        value = gamma.coerceIn(einkGammaTenthsRange),
        valueRange = einkGammaTenthsRange,
        steps = 0,
        label = stringResource(SYMR.strings.pref_eink_gamma),
        valueString = einkGammaFactor(gamma).toString(),
        onChange = { preferences.einkGamma.set(it) },
    )
    if (!isWebGpu) {
        val lineStrength by preferences.einkLineStrength.collectAsState()
        SliderItem(
            value = lineStrength.coerceIn(einkLineStrengthRange),
            valueRange = einkLineStrengthRange,
            steps = 0,
            label = stringResource(SYMR.strings.pref_eink_line_thickening),
            onChange = { preferences.einkLineStrength.set(it) },
        )
    }
}
