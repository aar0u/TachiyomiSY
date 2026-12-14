package eu.kanade.tachiyomi.ui.reader.viewer.webgpu

import ca.mpreg.webgpuviewer.filter.Lut3d
import kotlin.math.pow

/**
 * SY-specific file
 *
 * Applies the same gamma to the preview and the final tiles without a separate filter pass.
 */
internal fun einkDarkeningLut(gamma: Float): Lut3d {
    val size = 33
    val curve = FloatArray(size) { (it.toFloat() / (size - 1)).pow(gamma) }
    val data = FloatArray(size * size * size * 3)
    var offset = 0
    for (blue in curve) {
        for (green in curve) {
            for (red in curve) {
                data[offset++] = red
                data[offset++] = green
                data[offset++] = blue
            }
        }
    }
    return Lut3d(size, data)
}
