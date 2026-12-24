package com.example.engine

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class MeshBuffer(verticesAndNormals: FloatArray) {
    val vertexCount: Int = verticesAndNormals.size / 6
    val buffer: FloatBuffer = ByteBuffer.allocateDirect(verticesAndNormals.size * 4)
        .order(ByteOrder.nativeOrder())
        .asFloatBuffer()
        .apply {
            put(verticesAndNormals)
            position(0)
        }

    fun draw(aPos: Int, aNormal: Int) {
        buffer.position(0)
        GLES20.glVertexAttribPointer(aPos, 3, GLES20.GL_FLOAT, false, 24, buffer)
        GLES20.glEnableVertexAttribArray(aPos)
        if (aNormal >= 0) {
            buffer.position(3)
            GLES20.glVertexAttribPointer(aNormal, 3, GLES20.GL_FLOAT, false, 24, buffer)
            GLES20.glEnableVertexAttribArray(aNormal)
        }
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, vertexCount)
    }
}

class MeshPrimitives {
    val cube: MeshBuffer = buildCube()
    val plane: MeshBuffer = buildPlane()
    val cylinder: MeshBuffer = buildCylinder(16)
    val wheel: MeshBuffer = buildWheel(16)
    val sphere: MeshBuffer = buildSphere(12, 16)
    val cone: MeshBuffer = buildCone(14)
    val wedge: MeshBuffer = buildWedge()
    val skySphere: MeshBuffer = buildSkySphere(14, 24)

    private fun pushTri(
        out: MutableList<Float>,
        p1: FloatArray, p2: FloatArray, p3: FloatArray,
        nx: Float, ny: Float, nz: Float
    ) {
        out.add(p1[0]); out.add(p1[1]); out.add(p1[2]); out.add(nx); out.add(ny); out.add(nz)
        out.add(p2[0]); out.add(p2[1]); out.add(p2[2]); out.add(nx); out.add(ny); out.add(nz)
        out.add(p3[0]); out.add(p3[1]); out.add(p3[2]); out.add(nx); out.add(ny); out.add(nz)
    }

    private fun pushQuad(
        out: MutableList<Float>,
        p1: FloatArray, p2: FloatArray, p3: FloatArray, p4: FloatArray,
        nx: Float, ny: Float, nz: Float
    ) {
        pushTri(out, p1, p2, p3, nx, ny, nz)
        pushTri(out, p1, p3, p4, nx, ny, nz)
    }

    private fun buildCube(): MeshBuffer {
        val out = ArrayList<Float>(36 * 6)
        val h = 0.5f
        val p000 = floatArrayOf(-h, -h, -h)
        val p100 = floatArrayOf(h, -h, -h)
        val p110 = floatArrayOf(h, h, -h)
        val p010 = floatArrayOf(-h, h, -h)
        val p001 = floatArrayOf(-h, -h, h)
        val p101 = floatArrayOf(h, -h, h)
        val p111 = floatArrayOf(h, h, h)
        val p011 = floatArrayOf(-h, h, h)

        pushQuad(out, p001, p101, p111, p011, 0f, 0f, 1f)   // Front
        pushQuad(out, p100, p000, p010, p110, 0f, 0f, -1f)  // Back
        pushQuad(out, p011, p111, p110, p010, 0f, 1f, 0f)   // Top
        pushQuad(out, p000, p100, p101, p001, 0f, -1f, 0f)  // Bottom
        pushQuad(out, p101, p100, p110, p111, 1f, 0f, 0f)   // Right
        pushQuad(out, p000, p001, p011, p010, -1f, 0f, 0f)  // Left
        return MeshBuffer(out.toFloatArray())
    }

    private fun buildPlane(): MeshBuffer {
        val out = ArrayList<Float>(6 * 6)
        val h = 0.5f
        pushQuad(
            out,
            floatArrayOf(-h, 0f, h),
            floatArrayOf(h, 0f, h),
            floatArrayOf(h, 0f, -h),
            floatArrayOf(-h, 0f, -h),
            0f, 1f, 0f
        )
        return MeshBuffer(out.toFloatArray())
    }

    private fun buildWedge(): MeshBuffer {
        val out = ArrayList<Float>(24 * 6)
        val h = 0.5f
        // Flat base
        val b0 = floatArrayOf(-h, -h, h)
        val b1 = floatArrayOf(h, -h, h)
        val b2 = floatArrayOf(h, -h, -h)
        val b3 = floatArrayOf(-h, -h, -h)
        // High back edge
        val t2 = floatArrayOf(h, h, -h)
        val t3 = floatArrayOf(-h, h, -h)
        pushQuad(out, b3, b2, b1, b0, 0f, -1f, 0f) // bottom
        pushQuad(out, b2, b3, t3, t2, 0f, 0f, -1f) // back
        pushQuad(out, b0, b1, t2, t3, 0f, 0.707f, 0.707f) // sloped top
        pushTri(out, b1, b2, t2, 1f, 0f, 0f) // right
        pushTri(out, b3, b0, t3, -1f, 0f, 0f) // left
        return MeshBuffer(out.toFloatArray())
    }

    private fun buildCylinder(segs: Int): MeshBuffer {
        val out = ArrayList<Float>(segs * 12 * 6)
        val r = 0.5f
        val h = 0.5f
        val step = (2.0 * PI / segs).toFloat()
        for (i in 0 until segs) {
            val a0 = i * step
            val a1 = (i + 1) * step
            val c0 = cos(a0); val s0 = sin(a0)
            val c1 = cos(a1); val s1 = sin(a1)
            val p00 = floatArrayOf(c0 * r, -h, s0 * r)
            val p10 = floatArrayOf(c1 * r, -h, s1 * r)
            val p11 = floatArrayOf(c1 * r, h, s1 * r)
            val p01 = floatArrayOf(c0 * r, h, s0 * r)
            val nx = (c0 + c1) * 0.5f
            val nz = (s0 + s1) * 0.5f
            pushQuad(out, p00, p10, p11, p01, nx, 0f, nz)
            pushTri(out, floatArrayOf(0f, h, 0f), p01, p11, 0f, 1f, 0f)
            pushTri(out, floatArrayOf(0f, -h, 0f), p10, p00, 0f, -1f, 0f)
        }
        return MeshBuffer(out.toFloatArray())
    }

    // Cylinder oriented along X axis for wheels/tires
    private fun buildWheel(segs: Int): MeshBuffer {
        val out = ArrayList<Float>(segs * 12 * 6)
        val r = 0.5f
        val h = 0.5f
        val step = (2.0 * PI / segs).toFloat()
        for (i in 0 until segs) {
            val a0 = i * step
            val a1 = (i + 1) * step
            val c0 = cos(a0); val s0 = sin(a0)
            val c1 = cos(a1); val s1 = sin(a1)
            val p00 = floatArrayOf(-h, c0 * r, s0 * r)
            val p10 = floatArrayOf(-h, c1 * r, s1 * r)
            val p11 = floatArrayOf(h, c1 * r, s1 * r)
            val p01 = floatArrayOf(h, c0 * r, s0 * r)
            val ny = (c0 + c1) * 0.5f
            val nz = (s0 + s1) * 0.5f
            pushQuad(out, p00, p10, p11, p01, 0f, ny, nz)
            pushTri(out, floatArrayOf(h, 0f, 0f), p01, p11, 1f, 0f, 0f)
            pushTri(out, floatArrayOf(-h, 0f, 0f), p10, p00, -1f, 0f, 0f)
        }
        return MeshBuffer(out.toFloatArray())
    }

    private fun buildCone(segs: Int): MeshBuffer {
        val out = ArrayList<Float>(segs * 6 * 6)
        val r = 0.5f
        val h = 0.5f
        val step = (2.0 * PI / segs).toFloat()
        val apex = floatArrayOf(0f, h, 0f)
        for (i in 0 until segs) {
            val a0 = i * step
            val a1 = (i + 1) * step
            val c0 = cos(a0); val s0 = sin(a0)
            val c1 = cos(a1); val s1 = sin(a1)
            val p0 = floatArrayOf(c0 * r, -h, s0 * r)
            val p1 = floatArrayOf(c1 * r, -h, s1 * r)
            val nx = (c0 + c1) * 0.5f
            val nz = (s0 + s1) * 0.5f
            pushTri(out, p0, p1, apex, nx * 0.89f, 0.45f, nz * 0.89f)
            pushTri(out, floatArrayOf(0f, -h, 0f), p1, p0, 0f, -1f, 0f)
        }
        return MeshBuffer(out.toFloatArray())
    }

    private fun buildSphere(stacks: Int, slices: Int): MeshBuffer {
        val out = ArrayList<Float>(stacks * slices * 6 * 6)
        val r = 0.5f
        for (i in 0 until stacks) {
            val phi0 = (-PI / 2.0 + PI * i / stacks).toFloat()
            val phi1 = (-PI / 2.0 + PI * (i + 1) / stacks).toFloat()
            val y0 = sin(phi0); val r0 = cos(phi0)
            val y1 = sin(phi1); val r1 = cos(phi1)
            for (j in 0 until slices) {
                val t0 = (2.0 * PI * j / slices).toFloat()
                val t1 = (2.0 * PI * (j + 1) / slices).toFloat()
                val x00 = cos(t0) * r0; val z00 = sin(t0) * r0
                val x10 = cos(t1) * r0; val z10 = sin(t1) * r0
                val x11 = cos(t1) * r1; val z11 = sin(t1) * r1
                val x01 = cos(t0) * r1; val z01 = sin(t0) * r1

                fun pushV(nx: Float, ny: Float, nz: Float) {
                    out.add(nx * r); out.add(ny * r); out.add(nz * r)
                    out.add(nx); out.add(ny); out.add(nz)
                }
                pushV(x00, y0, z00); pushV(x10, y0, z10); pushV(x11, y1, z11)
                pushV(x00, y0, z00); pushV(x11, y1, z11); pushV(x01, y1, z01)
            }
        }
        return MeshBuffer(out.toFloatArray())
    }

    private fun buildSkySphere(stacks: Int, slices: Int): MeshBuffer {
        val out = ArrayList<Float>(stacks * slices * 6 * 6)
        val r = 1.0f
        for (i in 0 until stacks) {
            val phi0 = (-PI / 2.0 + PI * i / stacks).toFloat()
            val phi1 = (-PI / 2.0 + PI * (i + 1) / stacks).toFloat()
            val y0 = sin(phi0); val r0 = cos(phi0)
            val y1 = sin(phi1); val r1 = cos(phi1)
            for (j in 0 until slices) {
                val t0 = (2.0 * PI * j / slices).toFloat()
                val t1 = (2.0 * PI * (j + 1) / slices).toFloat()
                val x00 = cos(t0) * r0; val z00 = sin(t0) * r0
                val x10 = cos(t1) * r0; val z10 = sin(t1) * r0
                val x11 = cos(t1) * r1; val z11 = sin(t1) * r1
                val x01 = cos(t0) * r1; val z01 = sin(t0) * r1

                fun pushV(nx: Float, ny: Float, nz: Float) {
                    out.add(nx * r); out.add(ny * r); out.add(nz * r)
                    out.add(-nx); out.add(-ny); out.add(-nz)
                }
                // Inward facing triangles
                pushV(x00, y0, z00); pushV(x11, y1, z11); pushV(x10, y0, z10)
                pushV(x00, y0, z00); pushV(x01, y1, z01); pushV(x11, y1, z11)
            }
        }
        return MeshBuffer(out.toFloatArray())
    }
}
