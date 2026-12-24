package com.example.engine

import android.opengl.Matrix
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object Math3D {
    const val DEG_TO_RAD = (PI / 180.0).toFloat()
    const val RAD_TO_DEG = (180.0 / PI).toFloat()

    fun hexToRgb(hex: Long, out: FloatArray = FloatArray(3)): FloatArray {
        out[0] = ((hex shr 16) and 0xFFL) / 255f
        out[1] = ((hex shr 8) and 0xFFL) / 255f
        out[2] = (hex and 0xFFL) / 255f
        return out
    }

    fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

    fun clamp(v: Float, minV: Float, maxV: Float): Float = if (v < minV) minV else if (v > maxV) maxV else v

    fun lerpAngleDeg(current: Float, target: Float, t: Float): Float {
        var diff = ((target - current + 540f) % 360f) - 180f
        if (diff < -180f) diff += 360f
        return current + diff * clamp(t, 0f, 1f)
    }

    fun normalizeAngleDeg(angle: Float): Float {
        var a = angle % 360f
        if (a < 0f) a += 360f
        return a
    }

    fun forwardX(yawDeg: Float): Float = sin(yawDeg * DEG_TO_RAD)
    fun forwardZ(yawDeg: Float): Float = cos(yawDeg * DEG_TO_RAD)

    fun atan2Deg(x: Float, z: Float): Float = atan2(x.toDouble(), z.toDouble()).toFloat() * RAD_TO_DEG

    fun lengthXZ(x: Float, z: Float): Float = sqrt(x * x + z * z)

    fun lerpColor(c1: FloatArray, c2: FloatArray, t: Float, out: FloatArray): FloatArray {
        val k = clamp(t, 0f, 1f)
        out[0] = c1[0] + (c2[0] - c1[0]) * k
        out[1] = c1[1] + (c2[1] - c1[1]) * k
        out[2] = c1[2] + (c2[2] - c1[2]) * k
        return out
    }

    fun setTransform(
        matrix: FloatArray,
        x: Float,
        y: Float,
        z: Float,
        yawDeg: Float = 0f,
        pitchDeg: Float = 0f,
        rollDeg: Float = 0f,
        sx: Float = 1f,
        sy: Float = 1f,
        sz: Float = 1f
    ) {
        Matrix.setIdentityM(matrix, 0)
        Matrix.translateM(matrix, 0, x, y, z)
        if (yawDeg != 0f) Matrix.rotateM(matrix, 0, yawDeg, 0f, 1f, 0f)
        if (pitchDeg != 0f) Matrix.rotateM(matrix, 0, pitchDeg, 1f, 0f, 0f)
        if (rollDeg != 0f) Matrix.rotateM(matrix, 0, rollDeg, 0f, 0f, 1f)
        if (sx != 1f || sy != 1f || sz != 1f) Matrix.scaleM(matrix, 0, sx, sy, sz)
    }

    fun setChildTransform(
        parent: FloatArray,
        out: FloatArray,
        temp: FloatArray,
        lx: Float,
        ly: Float,
        lz: Float,
        yawDeg: Float = 0f,
        pitchDeg: Float = 0f,
        rollDeg: Float = 0f,
        sx: Float = 1f,
        sy: Float = 1f,
        sz: Float = 1f
    ) {
        setTransform(temp, lx, ly, lz, yawDeg, pitchDeg, rollDeg, sx, sy, sz)
        Matrix.multiplyMM(out, 0, parent, 0, temp, 0)
    }

    fun smoothDamp(current: Float, target: Float, rate: Float, dt: Float): Float {
        val factor = 1f - kotlin.math.exp(-rate * dt)
        return lerp(current, target, factor)
    }
}
