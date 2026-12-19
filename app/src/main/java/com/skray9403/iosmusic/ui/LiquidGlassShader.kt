package com.skray9403.iosmusic.ui

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.asComposeRenderEffect

/**
 * Real GPU AGSL optical refraction shader for iOS 26 Liquid Glass (_UILiquidLensView):
 * - Analytical rounded-capsule Signed Distance Field (SDF) with smooth dome bevel normal
 * - Center convex lens magnification (uMagnify > 1.0 for active tab lens & context orb)
 * - Clean rim bevel refraction + subtle RGB chromatic dispersion (zero dark inner-ring artifacts)
 * - Vibrancy saturation boost + dual-angle directional Fresnel specular caustics
 */
internal object LiquidGlassShader {

    const val AGSL_SOURCE: String = """
        uniform shader content;
        uniform float2 uSize;
        uniform float uCornerRadius;
        uniform float uRefractStrength;
        uniform float uBoost;
        uniform float uIsLight;
        uniform float uMagnify;

        float sdRoundedBox(float2 p, float2 b, float r) {
            float2 q = abs(p) - b + float2(r);
            return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;
        }

        half4 main(float2 fragCoord) {
            float2 halfSize = uSize * 0.5;
            float r = min(uCornerRadius, min(halfSize.x, halfSize.y));
            float2 p = fragCoord - halfSize;

            float d = sdRoundedBox(p, halfSize, r);
            float edgeDist = max(-d, 0.0);

            // Analytical SDF gradient (outward normal at the curved glass bevel)
            float eps = 1.5;
            float2 grad = float2(
                sdRoundedBox(p + float2(eps, 0.0), halfSize, r) - sdRoundedBox(p - float2(eps, 0.0), halfSize, r),
                sdRoundedBox(p + float2(0.0, eps), halfSize, r) - sdRoundedBox(p - float2(0.0, eps), halfSize, r)
            );
            float gLen = max(length(grad), 0.0001);
            float2 normal = grad / gLen;

            // Smooth curved bevel band where glass dome bends background light
            float bevelWidth = clamp(min(uSize.x, uSize.y) * 0.28, 11.0, 30.0);
            float bevelT = 1.0 - smoothstep(0.0, bevelWidth, edgeDist);
            float domeCurve = pow(bevelT, 2.2) * uRefractStrength * (1.0 + 0.40 * uBoost);

            // Optional center magnification (pulls UVs gently toward center for convex lens feel)
            float mag = max(uMagnify, 1.0);
            float2 baseCoord = halfSize + p / mag;

            float2 minC = float2(1.0, 1.0);
            float2 maxC = max(uSize - float2(1.0, 1.0), minC);

            // Subtle RGB chromatic dispersion along the curved rim
            float2 dispBase = -normal * domeCurve;
            float2 uvR = clamp(baseCoord + dispBase * 1.15, minC, maxC);
            float2 uvG = clamp(baseCoord + dispBase * 1.00, minC, maxC);
            float2 uvB = clamp(baseCoord + dispBase * 0.85, minC, maxC);

            half4 cR = content.eval(uvR);
            half4 cG = content.eval(uvG);
            half4 cB = content.eval(uvB);
            half4 refracted = half4(cR.r, cG.g, cB.b, cG.a);

            // Pure luminous Fresnel specular caustics (top-left primary + bottom-right bounce)
            float2 lightDir1 = normalize(float2(-0.52, -0.85));
            float2 lightDir2 = normalize(float2(0.48, 0.88));
            float rimMask = 1.0 - smoothstep(0.0, 3.2, edgeDist);
            float innerGlowMask = 1.0 - smoothstep(0.0, bevelWidth * 0.65, edgeDist);

            float spec1 = pow(max(dot(normal, lightDir1), 0.0), 2.1);
            float spec2 = pow(max(dot(normal, lightDir2), 0.0), 2.8);

            float specularStrength = (uIsLight > 0.5) ? 0.62 : 0.48;
            float rimHighlight = rimMask * (0.30 + 0.70 * spec1 + 0.35 * spec2) * (specularStrength + 0.22 * uBoost);
            float bevelSheen = innerGlowMask * (0.04 + 0.10 * spec1 + 0.06 * uBoost);

            half3 glassColor = refracted.rgb + half3(rimHighlight + bevelSheen);
            // iOS 26 vibrancy saturation boost + clean light clarity lift (zero muddy gray)
            half luma = dot(glassColor, half3(0.299, 0.587, 0.114));
            glassColor = mix(half3(luma), glassColor, half(1.26 + 0.10 * uBoost));
            if (uIsLight > 0.5) {
                glassColor = glassColor + half3(0.055);
            }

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
        isLight: Boolean,
        magnify: Float = 1f
    ): androidx.compose.ui.graphics.RenderEffect {
        shader.setFloatUniform("uSize", widthPx, heightPx)
        shader.setFloatUniform("uCornerRadius", cornerRadiusPx)
        shader.setFloatUniform("uRefractStrength", refractStrength)
        shader.setFloatUniform("uBoost", boost)
        shader.setFloatUniform("uIsLight", if (isLight) 1f else 0f)
        shader.setFloatUniform("uMagnify", magnify)
        return RenderEffect
            .createRuntimeShaderEffect(shader, "content")
            .asComposeRenderEffect()
    }
}
