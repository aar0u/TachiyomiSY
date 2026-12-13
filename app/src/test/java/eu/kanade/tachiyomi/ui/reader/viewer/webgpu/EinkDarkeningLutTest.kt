package eu.kanade.tachiyomi.ui.reader.viewer.webgpu

import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** SY-specific file */
class EinkDarkeningLutTest {

    @Test
    fun `gamma four applies to each channel and preserves black and white`() {
        val lut = einkDarkeningLut
        val last = lut.size - 1

        fun sample(red: Int, green: Int, blue: Int): FloatArray {
            val offset = 3 * (red + lut.size * (green + lut.size * blue))
            return lut.data.copyOfRange(offset, offset + 3)
        }

        assertArrayEquals(floatArrayOf(0f, 0f, 0f), sample(0, 0, 0))
        assertArrayEquals(floatArrayOf(1f, 1f, 1f), sample(last, last, last))
        val mixed = sample(last / 2, last / 4, last)
        assertEquals(0.0625f, mixed[0])
        assertEquals(0.00390625f, mixed[1])
        assertEquals(1f, mixed[2])
    }
}
