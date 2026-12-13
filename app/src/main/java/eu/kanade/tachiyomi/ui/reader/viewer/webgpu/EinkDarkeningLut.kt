package eu.kanade.tachiyomi.ui.reader.viewer.webgpu

import ca.mpreg.webgpuviewer.filter.Lut3d

/**
 * SY-specific file
 *
 * Applies the same gamma to the preview and the final tiles without a separate filter pass.
 */
internal val einkDarkeningLut by lazy {
    Lut3d.identity(size = 33).apply {
        for (i in data.indices) {
            val squared = data[i] * data[i]
            data[i] = squared * squared
        }
    }
}
