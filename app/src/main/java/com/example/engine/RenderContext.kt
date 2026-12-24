package com.example.engine

import android.opengl.GLES20
import android.opengl.Matrix

class RenderContext(
    val shaders: ShaderPrograms,
    val meshes: MeshPrimitives
) {
    val vpMatrix = FloatArray(16)
    val modelMatrix = FloatArray(16)
    val mvpMatrix = FloatArray(16)
    val tempMatrix = FloatArray(16)
    val childMatrix = FloatArray(16)

    private val colorScratch = FloatArray(3)
    var camX = 0f
    var camY = 6f
    var camZ = 14f
    var nightFactor = 0f
    var timeSec = 0f

    fun beginMainPass(
        sunDir: FloatArray,
        sunColor: FloatArray,
        skyAmbient: FloatArray,
        groundAmbient: FloatArray,
        fogColor: FloatArray,
        fogDensity: Float
    ) {
        GLES20.glUseProgram(shaders.mainProgram)
        GLES20.glUniform3fv(shaders.uSunDir, 1, sunDir, 0)
        GLES20.glUniform3fv(shaders.uSunColor, 1, sunColor, 0)
        GLES20.glUniform3fv(shaders.uSkyAmbient, 1, skyAmbient, 0)
        GLES20.glUniform3fv(shaders.uGroundAmbient, 1, groundAmbient, 0)
        GLES20.glUniform3fv(shaders.uFogColor, 1, fogColor, 0)
        GLES20.glUniform1f(shaders.uFogDensity, fogDensity)
        GLES20.glUniform3f(shaders.uCamPos, camX, camY, camZ)
        GLES20.glUniform1f(shaders.uNightFactor, nightFactor)
    }

    fun drawMesh(
        mesh: MeshBuffer,
        matrix: FloatArray,
        r: Float, g: Float, b: Float,
        spec: Float = 0.25f,
        shininess: Float = 24f,
        emissive: Float = 0f,
        alpha: Float = 1f,
        rim: Float = 0.2f,
        windowGrid: Float = 0f
    ) {
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, matrix, 0)
        GLES20.glUniformMatrix4fv(shaders.uMvp, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(shaders.uModel, 1, false, matrix, 0)
        GLES20.glUniform3f(shaders.uColor, r, g, b)
        GLES20.glUniform1f(shaders.uSpecStrength, spec)
        GLES20.glUniform1f(shaders.uShininess, shininess)
        GLES20.glUniform1f(shaders.uEmissive, emissive)
        GLES20.glUniform1f(shaders.uAlpha, alpha)
        GLES20.glUniform1f(shaders.uUseRim, rim)
        GLES20.glUniform1f(shaders.uWindowGrid, windowGrid)
        mesh.draw(shaders.aPos, shaders.aNormal)
    }

    fun drawBox(
        x: Float, y: Float, z: Float,
        sx: Float, sy: Float, sz: Float,
        hex: Long,
        yawDeg: Float = 0f, pitchDeg: Float = 0f, rollDeg: Float = 0f,
        spec: Float = 0.22f, shininess: Float = 24f,
        emissive: Float = 0f, alpha: Float = 1f, rim: Float = 0.18f, windowGrid: Float = 0f
    ) {
        Math3D.setTransform(modelMatrix, x, y, z, yawDeg, pitchDeg, rollDeg, sx, sy, sz)
        Math3D.hexToRgb(hex, colorScratch)
        drawMesh(meshes.cube, modelMatrix, colorScratch[0], colorScratch[1], colorScratch[2], spec, shininess, emissive, alpha, rim, windowGrid)
    }

    fun drawBoxRgb(
        x: Float, y: Float, z: Float,
        sx: Float, sy: Float, sz: Float,
        r: Float, g: Float, b: Float,
        yawDeg: Float = 0f,
        spec: Float = 0.22f, shininess: Float = 24f,
        emissive: Float = 0f, alpha: Float = 1f, rim: Float = 0.18f, windowGrid: Float = 0f
    ) {
        Math3D.setTransform(modelMatrix, x, y, z, yawDeg, 0f, 0f, sx, sy, sz)
        drawMesh(meshes.cube, modelMatrix, r, g, b, spec, shininess, emissive, alpha, rim, windowGrid)
    }

    fun drawChild(
        parent: FloatArray,
        mesh: MeshBuffer,
        lx: Float, ly: Float, lz: Float,
        sx: Float, sy: Float, sz: Float,
        hex: Long,
        yawDeg: Float = 0f, pitchDeg: Float = 0f, rollDeg: Float = 0f,
        spec: Float = 0.35f, shininess: Float = 40f,
        emissive: Float = 0f, alpha: Float = 1f, rim: Float = 0.3f
    ) {
        Math3D.setChildTransform(parent, childMatrix, tempMatrix, lx, ly, lz, yawDeg, pitchDeg, rollDeg, sx, sy, sz)
        Math3D.hexToRgb(hex, colorScratch)
        drawMesh(mesh, childMatrix, colorScratch[0], colorScratch[1], colorScratch[2], spec, shininess, emissive, alpha, rim, 0f)
    }

    fun drawChildRgb(
        parent: FloatArray,
        mesh: MeshBuffer,
        lx: Float, ly: Float, lz: Float,
        sx: Float, sy: Float, sz: Float,
        r: Float, g: Float, b: Float,
        yawDeg: Float = 0f, pitchDeg: Float = 0f, rollDeg: Float = 0f,
        spec: Float = 0.35f, shininess: Float = 40f,
        emissive: Float = 0f, alpha: Float = 1f, rim: Float = 0.3f
    ) {
        Math3D.setChildTransform(parent, childMatrix, tempMatrix, lx, ly, lz, yawDeg, pitchDeg, rollDeg, sx, sy, sz)
        drawMesh(mesh, childMatrix, r, g, b, spec, shininess, emissive, alpha, rim, 0f)
    }

    fun drawCylinder(
        x: Float, y: Float, z: Float,
        rx: Float, height: Float, rz: Float,
        hex: Long,
        spec: Float = 0.25f, shininess: Float = 24f, emissive: Float = 0f, alpha: Float = 1f
    ) {
        Math3D.setTransform(modelMatrix, x, y, z, 0f, 0f, 0f, rx, height, rz)
        Math3D.hexToRgb(hex, colorScratch)
        drawMesh(meshes.cylinder, modelMatrix, colorScratch[0], colorScratch[1], colorScratch[2], spec, shininess, emissive, alpha, 0.2f, 0f)
    }

    fun drawSphere(
        x: Float, y: Float, z: Float,
        sx: Float, sy: Float, sz: Float,
        hex: Long,
        spec: Float = 0.2f, shininess: Float = 18f, emissive: Float = 0f, alpha: Float = 1f
    ) {
        Math3D.setTransform(modelMatrix, x, y, z, 0f, 0f, 0f, sx, sy, sz)
        Math3D.hexToRgb(hex, colorScratch)
        drawMesh(meshes.sphere, modelMatrix, colorScratch[0], colorScratch[1], colorScratch[2], spec, shininess, emissive, alpha, 0.2f, 0f)
    }
}
