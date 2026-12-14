package eu.kanade.tachiyomi.ui.reader.viewer

import kotlin.math.sqrt

internal const val EINK_SHADOW_LIMIT = 0.4f
internal const val EINK_TONE_STRENGTH = 0.4f

/** Scale every channel by the same amount, using the peak so the inverse stays in gamut. */
internal fun einkToneScale(peak: Float, gamma: Float, inverse: Boolean = false): Float {
    if (peak <= EINK_SHADOW_LIMIT || gamma == 1f) return 1f
    val span = 1f - EINK_SHADOW_LIMIT
    val t = (peak - EINK_SHADOW_LIMIT) / span
    val strength = (gamma - 1f) * EINK_TONE_STRENGTH
    val b = 1f - strength * t
    val mapped = if (inverse) {
        2f * t / (b + sqrt(b * b + 4f * strength * t * t))
    } else {
        t / (1f + strength * t * (1f - t))
    }
    return (EINK_SHADOW_LIMIT + span * mapped) / peak
}
