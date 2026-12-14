package eu.kanade.tachiyomi.ui.reader.viewer.webgpu

import ca.mpreg.webgpuviewer.filter.Lut3d
import eu.kanade.tachiyomi.ui.reader.viewer.einkToneScale

/**
 * SY-specific file
 *
 * Applies the same tone curve to the preview and the final tiles without a separate filter pass.
 */
internal fun einkDarkeningLut(gamma: Float): Lut3d {
    val size = 33
    val values = FloatArray(size) { it.toFloat() / (size - 1) }
    val scales = FloatArray(size) { einkToneScale(values[it], gamma) }
    val data = FloatArray(size * size * size * 3)
    var offset = 0
    for (blue in values.indices) {
        for (green in values.indices) {
            for (red in values.indices) {
                val scale = scales[maxOf(red, green, blue)]
                data[offset++] = values[red] * scale
                data[offset++] = values[green] * scale
                data[offset++] = values[blue] * scale
            }
        }
    }
    return Lut3d(size, data)
}
