package eu.kanade.tachiyomi.ui.reader.viewer

import kotlin.math.sqrt

internal const val EINK_SHADOW_LIMIT = 0.4f
internal const val EINK_FULL_BOOST_START = 0.75f
internal const val EINK_FULL_BOOST_END = 0.86f
internal const val EINK_HIGHLIGHT_LIMIT = 0.96f
internal const val EINK_MIDTONE_INVERSE_STEPS = 16

internal fun einkToneStrength(gamma: Float): Float = (gamma.coerceAtMost(5f) - 1f) * 0.4f

// Keep the rise shallower than the identity curve so the mapping stays invertible.
internal fun einkMidtoneBoost(gamma: Float): Float = (gamma - 5f).coerceAtLeast(0f) * 0.14f

/** Scale every channel by the same amount, using the peak so the inverse stays in gamut. */
internal fun einkToneScale(peak: Float, gamma: Float, inverse: Boolean = false): Float {
    if (peak <= EINK_SHADOW_LIMIT || gamma == 1f) return 1f
    val span = 1f - EINK_SHADOW_LIMIT
    val strength = einkToneStrength(gamma)
    val boost = einkMidtoneBoost(gamma)
    if (inverse) {
        val t = (peak - EINK_SHADOW_LIMIT) / span
        val b = 1f - strength * t
        val mapped = 2f * t / (b + sqrt(b * b + 4f * strength * t * t))
        return undoMidtoneBoost(EINK_SHADOW_LIMIT + span * mapped, boost) / peak
    }
    val t = (boostMidtones(peak, boost) - EINK_SHADOW_LIMIT) / span
    val mapped = t / (1f + strength * t * (1f - t))
    return (EINK_SHADOW_LIMIT + span * mapped) / peak
}

private fun boostMidtones(value: Float, boost: Float): Float {
    if (boost == 0f || value <= EINK_SHADOW_LIMIT || value >= EINK_HIGHLIGHT_LIMIT) return value
    val rise = smoothstep(EINK_SHADOW_LIMIT, EINK_FULL_BOOST_START, value)
    val fade = 1f - smoothstep(EINK_FULL_BOOST_END, EINK_HIGHLIGHT_LIMIT, value)
    return value - boost * rise * fade
}

private fun smoothstep(start: Float, end: Float, value: Float): Float {
    val t = ((value - start) / (end - start)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

private fun undoMidtoneBoost(value: Float, boost: Float): Float {
    if (boost == 0f || value <= EINK_SHADOW_LIMIT || value >= EINK_HIGHLIGHT_LIMIT) return value
    var low = value
    var high = minOf(EINK_HIGHLIGHT_LIMIT, value + boost)
    repeat(EINK_MIDTONE_INVERSE_STEPS) {
        val mid = (low + high) * 0.5f
        if (boostMidtones(mid, boost) < value) low = mid else high = mid
    }
    return (low + high) * 0.5f
}
