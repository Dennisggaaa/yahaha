package com.heyyo.swing

import android.opengl.GLES30
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.*

class GameRenderer(val sim: Locomotion) : GLSurfaceView.Renderer {
    @Volatile var leftTouch=false
    @Volatile var rightTouch=false
    @Volatile var lookDx=0f
    @Volatile var lookDy=0f
    private var last=0L
    private var accumulator=0f
    private var program=0
    private var posHandle=0
    private var colorHandle=0
    private var mvpHandle=0
    private lateinit var vertices: FloatBuffer
    private val projection=FloatArray(16)
    private val view=FloatArray(16)
    private val model=FloatArray(16)
    private val mvp=FloatArray(16)
    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES30.glClearColor(0.035f,0.055f,0.09f,1f)
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)
        val vs="""#version 300 es
            layout(location=0) in vec3 aPosition;
            uniform mat4 uMvp;
            void main(){ gl_Position=uMvp*vec4(aPosition,1.0); }
        """
        val fs="""#version 300 es
            precision mediump float;
            uniform vec4 uColor;
            out vec4 fragColor;
            void main(){ fragColor=uColor; }
        """
        val v=compile(GLES30.GL_VERTEX_SHADER,vs); val f=compile(GLES30.GL_FRAGMENT_SHADER,fs)
        program=GLES30.glCreateProgram(); GLES30.glAttachShader(program,v); GLES30.glAttachShader(program,f); GLES30.glLinkProgram(program)
        val status=IntArray(1); GLES30.glGetProgramiv(program,GLES30.GL_LINK_STATUS,status,0)
        check(status[0]==GLES30.GL_TRUE) { "OpenGL program link failed" }
        posHandle=0; colorHandle=GLES30.glGetUniformLocation(program,"uColor"); mvpHandle=GLES30.glGetUniformLocation(program,"uMvp")
        vertices=ByteBuffer.allocateDirect(9*4).order(ByteOrder.nativeOrder()).asFloatBuffer()
    }
    private fun compile(type:Int, source:String):Int {
        val s=GLES30.glCreateShader(type); GLES30.glShaderSource(s,source); GLES30.glCompileShader(s)
        val ok=IntArray(1); GLES30.glGetShaderiv(s,GLES30.GL_COMPILE_STATUS,ok,0)
        check(ok[0]==GLES30.GL_TRUE) { GLES30.glGetShaderInfoLog(s) }
        return s
    }
    override fun onSurfaceChanged(gl:GL10?,w:Int,h:Int) {
        GLES30.glViewport(0,0,w,h)
        Matrix.perspectiveM(projection,0,65f,w.toFloat()/h.coerceAtLeast(1),0.05f,100f)
    }
    override fun onDrawFrame(gl:GL10?) {
        val now=System.nanoTime()
        if(last==0L) last=now
        accumulator += ((now-last)/1e9).toFloat().coerceIn(0f,PhysicsConfig.MAX_FRAME_DT); last=now
        sim.setLook(lookDx,lookDy); lookDx=0f; lookDy=0f
        var steps=0
        while(accumulator>=PhysicsConfig.FIXED_DT && steps<PhysicsConfig.MAX_STEPS) {
            sim.fixedUpdate(PhysicsConfig.FIXED_DT); accumulator-=PhysicsConfig.FIXED_DT; steps++
        }
        if(steps==PhysicsConfig.MAX_STEPS) accumulator=0f
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)
        val eyeX=sim.body.x; val eyeY=sim.body.y+PhysicsConfig.HEAD_OFFSET_Y; val eyeZ=sim.body.z
        val lookX=eyeX-sin(sim.yaw)*cos(sim.pitch); val lookY=eyeY+sin(sim.pitch); val lookZ=eyeZ-cos(sim.yaw)*cos(sim.pitch)
        Matrix.setLookAtM(view,0,eyeX,eyeY,eyeZ,lookX,lookY,lookZ,0f,1f,0f)
        GLES30.glUseProgram(program)
        drawCube(0f,-0.15f,0f,12f,0.2f,12f,0.15f,0.28f,0.34f)
        drawCube(sim.body.x,sim.body.y,sim.body.z,0.45f,0.9f,0.35f,0.3f,0.78f,0.72f)
        drawCube(sim.left.position.x,sim.left.position.y,sim.left.position.z,0.2f,0.2f,0.2f,0.95f,0.55f,0.28f)
        drawCube(sim.right.position.x,sim.right.position.y,sim.right.position.z,0.2f,0.2f,0.2f,0.28f,0.72f,0.98f)
    }
    private fun drawCube(x:Float,y:Float,z:Float,sx:Float,sy:Float,sz:Float,r:Float,g:Float,b:Float) {
        val v=floatArrayOf(
            -1f,-1f,-1f, 1f,-1f,-1f, 1f,1f,-1f, -1f,-1f,-1f, 1f,1f,-1f, -1f,1f,-1f,
            -1f,-1f,1f, 1f,1f,1f, 1f,-1f,1f, -1f,-1f,1f, -1f,1f,1f, 1f,1f,1f,
            -1f,-1f,-1f, -1f,1f,-1f, -1f,1f,1f, -1f,-1f,-1f, -1f,1f,1f, -1f,-1f,1f,
            1f,-1f,-1f, 1f,-1f,1f, 1f,1f,1f, 1f,-1f,-1f, 1f,1f,1f, 1f,1f,-1f,
            -1f,1f,-1f, 1f,1f,-1f, 1f,1f,1f, -1f,1f,-1f, 1f,1f,1f, -1f,1f,1f,
            -1f,-1f,-1f, -1f,-1f,1f, 1f,-1f,1f, -1f,-1f,-1f, 1f,-1f,1f, 1f,-1f,-1f)
        vertices.clear(); vertices.put(v); vertices.position(0)
        Matrix.setIdentityM(model,0); Matrix.translateM(model,0,x,y,z); Matrix.scaleM(model,0,sx,sy,sz)
        Matrix.multiplyMM(mvp,0,view,0,model,0); Matrix.multiplyMM(mvp,0,projection,0,mvp,0)
        GLES30.glUniformMatrix4fv(mvpHandle,1,false,mvp,0); GLES30.glUniform4f(colorHandle,r,g,b,1f)
        GLES30.glEnableVertexAttribArray(posHandle); GLES30.glVertexAttribPointer(posHandle,3,GLES30.GL_FLOAT,false,0,vertices)
        GLES30.glDrawArrays(GLES30.GL_TRIANGLES,0,36); GLES30.glDisableVertexAttribArray(posHandle)
    }
}
