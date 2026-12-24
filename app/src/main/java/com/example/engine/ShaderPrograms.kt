package com.example.engine

import android.opengl.GLES20
import android.util.Log

class ShaderPrograms {
    // Main stylized-realistic PBR-inspired shader (Lambert + Hemisphere + Blinn-Phong + Fresnel rim + fog)
    val mainProgram: Int
    val uMvp: Int
    val uModel: Int
    val uColor: Int
    val uSunDir: Int
    val uSunColor: Int
    val uSkyAmbient: Int
    val uGroundAmbient: Int
    val uFogColor: Int
    val uFogDensity: Int
    val uCamPos: Int
    val uSpecStrength: Int
    val uShininess: Int
    val uEmissive: Int
    val uAlpha: Int
    val uUseRim: Int
    val uWindowGrid: Int
    val uNightFactor: Int
    val aPos: Int
    val aNormal: Int

    // Sky Dome Gradient + Sun/Moon Glow Shader
    val skyProgram: Int
    val sMvp: Int
    val sTopColor: Int
    val sMidColor: Int
    val sHorizonColor: Int
    val sSunDir: Int
    val sSunColor: Int
    val sPos: Int

    // Animated Ocean & Pool Water Shader
    val waterProgram: Int
    val wMvp: Int
    val wModel: Int
    val wColor: Int
    val wDeepColor: Int
    val wSunDir: Int
    val wSunColor: Int
    val wFogColor: Int
    val wFogDensity: Int
    val wCamPos: Int
    val wTime: Int
    val wWaveAmp: Int
    val wAlpha: Int
    val wPos: Int

    init {
        mainProgram = linkProgram(MAIN_VERT, MAIN_FRAG)
        uMvp = GLES20.glGetUniformLocation(mainProgram, "uMvp")
        uModel = GLES20.glGetUniformLocation(mainProgram, "uModel")
        uColor = GLES20.glGetUniformLocation(mainProgram, "uColor")
        uSunDir = GLES20.glGetUniformLocation(mainProgram, "uSunDir")
        uSunColor = GLES20.glGetUniformLocation(mainProgram, "uSunColor")
        uSkyAmbient = GLES20.glGetUniformLocation(mainProgram, "uSkyAmbient")
        uGroundAmbient = GLES20.glGetUniformLocation(mainProgram, "uGroundAmbient")
        uFogColor = GLES20.glGetUniformLocation(mainProgram, "uFogColor")
        uFogDensity = GLES20.glGetUniformLocation(mainProgram, "uFogDensity")
        uCamPos = GLES20.glGetUniformLocation(mainProgram, "uCamPos")
        uSpecStrength = GLES20.glGetUniformLocation(mainProgram, "uSpecStrength")
        uShininess = GLES20.glGetUniformLocation(mainProgram, "uShininess")
        uEmissive = GLES20.glGetUniformLocation(mainProgram, "uEmissive")
        uAlpha = GLES20.glGetUniformLocation(mainProgram, "uAlpha")
        uUseRim = GLES20.glGetUniformLocation(mainProgram, "uUseRim")
        uWindowGrid = GLES20.glGetUniformLocation(mainProgram, "uWindowGrid")
        uNightFactor = GLES20.glGetUniformLocation(mainProgram, "uNightFactor")
        aPos = GLES20.glGetAttribLocation(mainProgram, "aPos")
        aNormal = GLES20.glGetAttribLocation(mainProgram, "aNormal")

        skyProgram = linkProgram(SKY_VERT, SKY_FRAG)
        sMvp = GLES20.glGetUniformLocation(skyProgram, "uMvp")
        sTopColor = GLES20.glGetUniformLocation(skyProgram, "uTopColor")
        sMidColor = GLES20.glGetUniformLocation(skyProgram, "uMidColor")
        sHorizonColor = GLES20.glGetUniformLocation(skyProgram, "uHorizonColor")
        sSunDir = GLES20.glGetUniformLocation(skyProgram, "uSunDir")
        sSunColor = GLES20.glGetUniformLocation(skyProgram, "uSunColor")
        sPos = GLES20.glGetAttribLocation(skyProgram, "aPos")

        waterProgram = linkProgram(WATER_VERT, WATER_FRAG)
        wMvp = GLES20.glGetUniformLocation(waterProgram, "uMvp")
        wModel = GLES20.glGetUniformLocation(waterProgram, "uModel")
        wColor = GLES20.glGetUniformLocation(waterProgram, "uColor")
        wDeepColor = GLES20.glGetUniformLocation(waterProgram, "uDeepColor")
        wSunDir = GLES20.glGetUniformLocation(waterProgram, "uSunDir")
        wSunColor = GLES20.glGetUniformLocation(waterProgram, "uSunColor")
        wFogColor = GLES20.glGetUniformLocation(waterProgram, "uFogColor")
        wFogDensity = GLES20.glGetUniformLocation(waterProgram, "uFogDensity")
        wCamPos = GLES20.glGetUniformLocation(waterProgram, "uCamPos")
        wTime = GLES20.glGetUniformLocation(waterProgram, "uTime")
        wWaveAmp = GLES20.glGetUniformLocation(waterProgram, "uWaveAmp")
        wAlpha = GLES20.glGetUniformLocation(waterProgram, "uAlpha")
        wPos = GLES20.glGetAttribLocation(waterProgram, "aPos")
    }

    private fun compileShader(type: Int, src: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, src)
        GLES20.glCompileShader(shader)
        val compiled = IntArray(1)
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, compiled, 0)
        if (compiled[0] == 0) {
            Log.e("ShaderPrograms", "Compile error: ${GLES20.glGetShaderInfoLog(shader)}")
        }
        return shader
    }

    private fun linkProgram(vertSrc: String, fragSrc: String): Int {
        val v = compileShader(GLES20.GL_VERTEX_SHADER, vertSrc)
        val f = compileShader(GLES20.GL_FRAGMENT_SHADER, fragSrc)
        val p = GLES20.glCreateProgram()
        GLES20.glAttachShader(p, v)
        GLES20.glAttachShader(p, f)
        GLES20.glLinkProgram(p)
        val linked = IntArray(1)
        GLES20.glGetProgramiv(p, GLES20.GL_LINK_STATUS, linked, 0)
        if (linked[0] == 0) {
            Log.e("ShaderPrograms", "Link error: ${GLES20.glGetProgramInfoLog(p)}")
        }
        GLES20.glDeleteShader(v)
        GLES20.glDeleteShader(f)
        return p
    }

    companion object {
        private const val MAIN_VERT = """
            uniform mat4 uMvp;
            uniform mat4 uModel;
            attribute vec3 aPos;
            attribute vec3 aNormal;
            varying vec3 vWorldPos;
            varying vec3 vNormal;
            varying vec3 vLocalPos;
            void main() {
                vec4 wp = uModel * vec4(aPos, 1.0);
                vWorldPos = wp.xyz;
                vLocalPos = aPos;
                vNormal = normalize(mat3(uModel[0].xyz, uModel[1].xyz, uModel[2].xyz) * aNormal);
                gl_Position = uMvp * vec4(aPos, 1.0);
            }
        """

        private const val MAIN_FRAG = """
            precision mediump float;
            uniform vec3 uColor;
            uniform vec3 uSunDir;
            uniform vec3 uSunColor;
            uniform vec3 uSkyAmbient;
            uniform vec3 uGroundAmbient;
            uniform vec3 uFogColor;
            uniform float uFogDensity;
            uniform vec3 uCamPos;
            uniform float uSpecStrength;
            uniform float uShininess;
            uniform float uEmissive;
            uniform float uAlpha;
            uniform float uUseRim;
            uniform float uWindowGrid;
            uniform float uNightFactor;
            varying vec3 vWorldPos;
            varying vec3 vNormal;
            varying vec3 vLocalPos;

            void main() {
                vec3 n = normalize(vNormal);
                vec3 viewDir = normalize(uCamPos - vWorldPos);
                vec3 lDir = normalize(uSunDir);

                // Hemisphere ambient light
                float hemi = n.y * 0.5 + 0.5;
                vec3 ambient = mix(uGroundAmbient, uSkyAmbient, hemi);

                // Wrapped diffuse for rich stylized-realistic shading
                float ndl = max(dot(n, lDir), 0.0);
                float softNdl = clamp((dot(n, lDir) + 0.18) / 1.18, 0.0, 1.0);
                vec3 diffuse = uSunColor * (ndl * 0.78 + softNdl * 0.22);

                // Blinn-Phong glossy specular reflection
                vec3 hVec = normalize(lDir + viewDir);
                float spec = pow(max(dot(n, hVec), 0.0), uShininess) * uSpecStrength;
                vec3 specColor = mix(uSunColor, vec3(1.0, 0.96, 0.88), 0.35) * spec;

                // Subtle Fresnel sky reflection rim for luxury paint & glass
                float fres = pow(1.0 - max(dot(n, viewDir), 0.0), 3.0);
                vec3 rim = uSkyAmbient * fres * uUseRim * 0.6;

                vec3 baseColor = uColor;

                // Procedural glowing skyscraper windows for coastal metropolis skyline
                float windowGlow = 0.0;
                if (uWindowGrid > 0.5 && abs(n.y) < 0.4) {
                    float wx = abs(fract(vWorldPos.x * 0.32 + vWorldPos.z * 0.32) - 0.5);
                    float wy = abs(fract(vWorldPos.y * 0.24) - 0.5);
                    if (wx < 0.30 && wy < 0.26) {
                        float seed = fract(sin(floor(vWorldPos.y * 0.24) * 19.3 + floor((vWorldPos.x + vWorldPos.z) * 0.32) * 41.7) * 43758.5);
                        if (seed > 0.38) {
                            baseColor = mix(baseColor, vec3(0.45, 0.72, 0.95), 0.45 * (1.0 - uNightFactor));
                            vec3 warmWin = mix(vec3(1.0, 0.82, 0.48), vec3(0.65, 0.88, 1.0), fract(seed * 7.3));
                            baseColor = mix(baseColor, warmWin, uNightFactor * 0.88);
                            windowGlow = uNightFactor * 0.95 + 0.12;
                        } else {
                            baseColor = mix(baseColor, vec3(0.08, 0.14, 0.22), 0.5);
                        }
                    }
                }

                vec3 lit = baseColor * (ambient + diffuse) + specColor + rim;
                lit = mix(lit, baseColor, clamp(uEmissive + windowGlow * 0.65, 0.0, 1.0));

                // Subtle distance exponential fog
                float dist = length(uCamPos - vWorldPos);
                float fogAmt = 1.0 - exp(-dist * dist * uFogDensity * uFogDensity);
                fogAmt = clamp(fogAmt, 0.0, 1.0);
                vec3 finalColor = mix(lit, uFogColor, fogAmt);

                gl_FragColor = vec4(finalColor, uAlpha);
            }
        """

        private const val SKY_VERT = """
            uniform mat4 uMvp;
            attribute vec3 aPos;
            varying vec3 vDir;
            void main() {
                vDir = normalize(aPos);
                gl_Position = uMvp * vec4(aPos, 1.0);
            }
        """

        private const val SKY_FRAG = """
            precision mediump float;
            uniform vec3 uTopColor;
            uniform vec3 uMidColor;
            uniform vec3 uHorizonColor;
            uniform vec3 uSunDir;
            uniform vec3 uSunColor;
            varying vec3 vDir;
            void main() {
                vec3 d = normalize(vDir);
                float h = clamp(d.y, 0.0, 1.0);
                vec3 col = mix(uHorizonColor, uMidColor, smoothstep(0.0, 0.26, h));
                col = mix(col, uTopColor, smoothstep(0.22, 0.82, h));

                // Sun/Moon disc + atmospheric golden halo
                float sunDot = max(dot(d, normalize(uSunDir)), 0.0);
                float halo = pow(sunDot, 10.0) * 0.42;
                float disc = smoothstep(0.9965, 0.9988, sunDot) * 1.4;
                col += uSunColor * (halo + disc);

                // Soft warm horizon haze below y=0
                if (d.y < 0.0) {
                    col = mix(uHorizonColor, uTopColor * 0.5, clamp(-d.y * 2.5, 0.0, 1.0));
                }
                gl_FragColor = vec4(col, 1.0);
            }
        """

        private const val WATER_VERT = """
            uniform mat4 uMvp;
            uniform mat4 uModel;
            uniform float uTime;
            uniform float uWaveAmp;
            attribute vec3 aPos;
            varying vec3 vWorldPos;
            void main() {
                vec4 wp = uModel * vec4(aPos, 1.0);
                float wave = sin(wp.x * 0.14 + uTime * 1.6) * 0.5 + cos(wp.z * 0.18 + uTime * 1.2) * 0.5;
                wp.y += wave * uWaveAmp;
                vWorldPos = wp.xyz;
                gl_Position = uMvp * vec4(aPos.x, aPos.y + wave * uWaveAmp * 0.2, aPos.z, 1.0);
            }
        """

        private const val WATER_FRAG = """
            precision mediump float;
            uniform vec3 uColor;
            uniform vec3 uDeepColor;
            uniform vec3 uSunDir;
            uniform vec3 uSunColor;
            uniform vec3 uFogColor;
            uniform float uFogDensity;
            uniform vec3 uCamPos;
            uniform float uTime;
            uniform float uAlpha;
            varying vec3 vWorldPos;
            void main() {
                float w1 = sin(vWorldPos.x * 0.35 + uTime * 1.8) * cos(vWorldPos.z * 0.29 + uTime * 1.3);
                float w2 = sin((vWorldPos.x - vWorldPos.z) * 0.55 - uTime * 2.2);
                vec3 n = normalize(vec3(w1 * 0.12 + w2 * 0.06, 1.0, w2 * 0.10 - w1 * 0.05));
                vec3 viewDir = normalize(uCamPos - vWorldPos);
                vec3 lDir = normalize(uSunDir);

                float fres = pow(1.0 - max(dot(n, viewDir), 0.0), 2.5);
                vec3 col = mix(uDeepColor, uColor, clamp(0.42 + w1 * 0.22 + fres * 0.36, 0.0, 1.0));

                vec3 hVec = normalize(lDir + viewDir);
                float spec = pow(max(dot(n, hVec), 0.0), 96.0) * 1.6;
                float broadSpec = pow(max(dot(n, hVec), 0.0), 16.0) * 0.28;
                col += uSunColor * (spec + broadSpec);

                // Shimmering sky reflection tint
                col = mix(col, uFogColor, fres * 0.32);

                float dist = length(uCamPos - vWorldPos);
                float fogAmt = clamp(1.0 - exp(-dist * dist * uFogDensity * uFogDensity), 0.0, 1.0);
                col = mix(col, uFogColor, fogAmt);
                gl_FragColor = vec4(col, uAlpha);
            }
        """
    }
}
