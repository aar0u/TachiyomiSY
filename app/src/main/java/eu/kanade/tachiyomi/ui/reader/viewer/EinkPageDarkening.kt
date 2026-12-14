package eu.kanade.tachiyomi.ui.reader.viewer

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer

/**
 * SY-specific file
 *
 * Filter the viewport rather than each page so tall strips don't need their own offscreen layer.
 */
internal fun Modifier.einkPageDarkening(enabled: Boolean): Modifier {
    if (!enabled || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return this
    return graphicsLayer { renderEffect = EinkDarkeningEffect.effect }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private object EinkDarkeningEffect {
    val effect = RenderEffect.createRuntimeShaderEffect(RuntimeShader(GAMMA_SHADER), "page").asComposeRenderEffect()
}

private const val GAMMA_SHADER = """
uniform shader page;

half4 main(float2 position) {
    half4 color = page.eval(position);
    if (color.a == 0.0) return color;
    float3 rgb = clamp(float3(color.rgb) / float(color.a), 0.0, 1.0);
    float3 squared = rgb * rgb;
    return half4(squared * squared * color.a, color.a);
}
"""
