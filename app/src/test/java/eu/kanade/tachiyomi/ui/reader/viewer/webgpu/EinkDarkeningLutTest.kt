package eu.kanade.tachiyomi.ui.reader.viewer.webgpu

import eu.kanade.tachiyomi.ui.reader.setting.einkGammaFactor
import eu.kanade.tachiyomi.ui.reader.viewer.einkMidtoneBoost
import eu.kanade.tachiyomi.ui.reader.viewer.einkToneScale
import eu.kanade.tachiyomi.ui.reader.viewer.einkToneStrength
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.math.roundToInt

/** SY-specific file */
class EinkDarkeningLutTest {

    @Test
    fun `tone curve preserves shadows and endpoints and scales color together`() {
        val lut = einkDarkeningLut(gamma = 4f)
        val last = lut.size - 1

        fun sample(red: Int, green: Int, blue: Int): FloatArray {
            val offset = 3 * (red + lut.size * (green + lut.size * blue))
            return lut.data.copyOfRange(offset, offset + 3)
        }

        assertArrayEquals(floatArrayOf(0f, 0f, 0f), sample(0, 0, 0))
        assertArrayEquals(floatArrayOf(1f, 1f, 1f), sample(last, last, last))
        assertArrayEquals(floatArrayOf(0.25f, 0.125f, 0.375f), sample(8, 4, 12))

        val mixed = sample(24, 16, 8)
        assertTrue(mixed[0] in 0.63f..0.68f)
        assertEquals(mixed[0] * 2f / 3f, mixed[1], 0.000001f)
        assertEquals(mixed[0] / 3f, mixed[2], 0.000001f)
    }

    @Test
    fun `only the top of the slider adds extra midtone darkening`() {
        for (tenths in 10..50) {
            val gamma = einkGammaFactor(tenths)
            assertEquals((gamma - 1f) * 0.4f, einkToneStrength(gamma))
            assertEquals(0f, einkMidtoneBoost(gamma))
        }
        val base = einkDarkeningLut(gamma = 5f).data
        val middle = einkDarkeningLut(gamma = 5.5f).data
        val strong = einkDarkeningLut(gamma = 6f).data
        val midtone = 3 * 24
        assertTrue(strong[midtone] < middle[midtone] && middle[midtone] < base[midtone])
        assertTrue(base[midtone] - strong[midtone] > 0.07f)
        assertEquals(base[3 * 12], strong[3 * 12])
        assertEquals(base[3 * 31], strong[3 * 31])
        assertEquals(base[3 * 32], strong[3 * 32])
    }

    @Test
    fun `strong setting keeps weight in light grays but preserves near white`() {
        fun gray(input: Int, gamma: Float): Int = (input * einkToneScale(input / 255f, gamma)).roundToInt()

        assertTrue(gray(200, 6f) in 145..149)
        assertTrue(gray(224, 6f) in 164..169)
        assertEquals(gray(245, 5f), gray(245, 6f))
        assertEquals(gray(250, 5f), gray(250, 6f))
    }

    @Test
    fun `tone is monotonic and reversible for chrome`() {
        for (tenths in 10..60) {
            val gamma = einkGammaFactor(tenths)
            var previous = -1f
            for (level in 0..255) {
                val peak = level / 255f
                val mapped = peak * einkToneScale(peak, gamma)
                assertTrue(mapped > previous)
                assertEquals(peak, mapped * einkToneScale(mapped, gamma, inverse = true), 0.000002f)
                previous = mapped
            }
        }
    }

    @Test
    fun `restored gamma is clamped to the slider range`() {
        assertEquals(1f, einkGammaFactor(Int.MIN_VALUE))
        assertEquals(6f, einkGammaFactor(Int.MAX_VALUE))
    }
}
