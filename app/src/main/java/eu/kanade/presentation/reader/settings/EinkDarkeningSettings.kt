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

    EinkStepSlider(
        preference = preferences.einkGamma,
        valueRange = einkGammaTenthsRange,
        label = stringResource(SYMR.strings.pref_eink_gamma),
        valueString = { einkGammaFactor(it).toString() },
    )
    if (!isWebGpu) {
        EinkStepSlider(
            preference = preferences.einkLineStrength,
            valueRange = einkLineStrengthRange,
            label = stringResource(SYMR.strings.pref_eink_line_thickening),
        )
    }
}
