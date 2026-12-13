package com.heyyo.swing

import android.app.Activity
import android.os.Bundle
import android.view.*
import android.opengl.GLSurfaceView
import android.widget.TextView
import android.graphics.Color
import android.view.Gravity

class MainActivity : Activity() {
    private lateinit var surface: GLSurfaceView
    private lateinit var renderer: GameRenderer
    private var downX=0f
    private var downY=0f
    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility=(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_STABLE)
        val root=android.widget.FrameLayout(this)
        surface=GLSurfaceView(this).apply {
            setEGLContextClientVersion(3)
            renderer=GameRenderer(Locomotion()).also { this@MainActivity.renderer=it }
            setRenderer(this@MainActivity.renderer)
            renderMode=GLSurfaceView.RENDERMODE_CONTINUOUSLY
            setOnTouchListener { _, event ->
                when(event.actionMasked) {
                    MotionEvent.ACTION_DOWN,MotionEvent.ACTION_POINTER_DOWN -> { downX=event.x; downY=event.y; true }
                    MotionEvent.ACTION_MOVE -> {
                        val dx=event.x-downX; val dy=event.y-downY
                        if(event.x<width*0.5f) renderer.sim.moveHand(true,dx,dy)
                        else { renderer.sim.setLook(dx,dy) }
                        downX=event.x; downY=event.y; true
                    }
                    else -> true
                }
            }
        }
        root.addView(surface)
        val hud=TextView(this).apply { text="HEY YO SWING   •   LEFT: HAND   •   RIGHT: LOOK"; setTextColor(Color.WHITE); textSize=12f; setPadding(20,16,20,16); gravity=Gravity.TOP }
        root.addView(hud)
        setContentView(root)
    }
    override fun onResume(){ super.onResume(); if(::surface.isInitialized) surface.onResume() }
    override fun onPause(){ if(::surface.isInitialized) surface.onPause(); super.onPause() }
}
