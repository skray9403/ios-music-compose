package com.skray9403.iosmusic.ui

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.asComposeRenderEffect

/**
 * Real GPU AGSL optical refraction shader approximating iOS 26 _UILiquidLensView (SDFView + ClearGlassView):
 * - Computes an analytical rounded-capsule Signed Distance Field (SDF)
 * - Bends backdrop pixels along the curved bevel with subtle RGB chromatic dispersion
 * - Adds directional Fresnel rim specular highlights + soft internal glass sheen
 */
internal object LiquidGlassShader {

    const val AGSL_SOURCE: String = """
        uniform shader content;
        uniform float2 uSize;
        uniform float uCornerRadius;
        uniform float uRefractStrength;
        uniform float uBoost;
        uniform float uIsLight;

        float sdRoundedBox(float2 p, float2 b, float r) {
            float2 q = abs(p) - b + float2(r);
            return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;
        }

        half4 main(float2 fragCoord) {
            float2 halfSize = uSize * 0.5;
            float r = min(uCornerRadius, min(halfSize.x, halfSize.y));
            float2 p = fragCoord - halfSize;

            float d = sdRoundedBox(p, halfSize, r);
            // Distance inward from the glass edge in pixels (0 at rim, positive inside)
            float edgeDist = max(-d, 0.0);

            // Analytical SDF gradient (outward normal at the curved glass bevel)
            float eps = 1.5;
            float2 grad = float2(
                sdRoundedBox(p + float2(eps, 0.0), halfSize, r) - sdRoundedBox(p - float2(eps, 0.0), halfSize, r),
                sdRoundedBox(p + float2(0.0, eps), halfSize, r) - sdRoundedBox(p - float2(0.0, eps), halfSize, r)
            );
            float gLen = max(length(grad), 0.0001);
            float2 normal = grad / gLen;

            // Bevel band width (~18px at 420dpi) where optical lens curvature bends light
            float bevelWidth = clamp(min(uSize.x, uSize.y) * 0.24, 10.0, 26.0);
            float bevelT = 1.0 - smoothstep(0.0, bevelWidth, edgeDist);
            // Steep curved lens displacement near the rim
            float lensCurve = bevelT * bevelT * uRefractStrength * (1.0 + 0.35 * uBoost);

            float2 minC = float2(1.0, 1.0);
            float2 maxC = max(uSize - float2(1.0, 1.0), minC);

            // Chromatic dispersion across RGB channels along the refracted rim
            float2 dispBase = -normal * lensCurve;
            float2 uvR = clamp(fragCoord + dispBase * 1.14, minC, maxC);
            float2 uvG = clamp(fragCoord + dispBase * 1.00, minC, maxC);
            float2 uvB = clamp(fragCoord + dispBase * 0.86, minC, maxC);

            half4 cR = content.eval(uvR);
            half4 cG = content.eval(uvG);
            half4 cB = content.eval(uvB);
            half4 refracted = half4(cR.r, cG.g, cB.b, cG.a);

            // Directional Fresnel specular caustic (top-left primary + bottom-right bounce)
            float2 lightDir1 = normalize(float2(-0.55, -0.83));
            float2 lightDir2 = normalize(float2(0.50, 0.86));
            float rimMask = 1.0 - smoothstep(0.0, 3.2, edgeDist);
            float innerGlowMask = 1.0 - smoothstep(0.0, bevelWidth * 0.65, edgeDist);

            float spec1 = pow(max(dot(normal, lightDir1), 0.0), 2.2);
            float spec2 = pow(max(dot(normal, lightDir2), 0.0), 3.0);

            float specularStrength = (uIsLight > 0.5) ? 0.55 : 0.42;
            float rimHighlight = rimMask * (0.28 + 0.72 * spec1 + 0.32 * spec2) * (specularStrength + 0.22 * uBoost);
            float bevelSheen = innerGlowMask * (0.06 + 0.10 * spec1 + 0.06 * uBoost);

            half3 glassColor = refracted.rgb + half3(rimHighlight + bevelSheen);
            // Slight saturation/clarity lift inside the liquid glass lens
            half luma = dot(glassColor, half3(0.299, 0.587, 0.114));
            glassColor = mix(half3(luma), glassColor, half(1.08 + 0.06 * uBoost));

            return half4(clamp(glassColor, half3(0.0), half3(1.0)), refracted.a);
        }
    """

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    fun createEffect(
        shader: RuntimeShader,
        widthPx: Float,
        heightPx: Float,
        cornerRadiusPx: Float,
        refractStrength: Float,
        boost: Float,
        isLight: Boolean
    ): androidx.compose.ui.graphics.RenderEffect {
        shader.setFloatUniform("uSize", widthPx, heightPx)
        shader.setFloatUniform("uCornerRadius", cornerRadiusPx)
        shader.setFloatUniform("uRefractStrength", refractStrength)
        shader.setFloatUniform("uBoost", boost)
        shader.setFloatUniform("uIsLight", if (isLight) 1f else 0f)
        return RenderEffect
            .createRuntimeShaderEffect(shader, "content")
            .asComposeRenderEffect()
    }
}
