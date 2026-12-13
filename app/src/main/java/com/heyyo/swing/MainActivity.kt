package com.heyyo.swing

import android.app.Activity
import android.os.Bundle
import android.view.*
import android.opengl.GLSurfaceView
import android.widget.TextView
import android.graphics.Color
import android.view.Gravity
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager

class MainActivity : Activity(), SensorEventListener {
    private lateinit var surface: GLSurfaceView
    private lateinit var renderer: GameRenderer
    private lateinit var sensors: SensorManager
    private var gyro: Sensor? = null
    private var lastGyroNs = 0L
    private val pointerX = HashMap<Int, Float>()
    private val pointerY = HashMap<Int, Float>()
    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility=(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_STABLE)
        sensors=getSystemService(Context.SENSOR_SERVICE) as SensorManager
        gyro=sensors.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        val root=android.widget.FrameLayout(this)
        surface=GLSurfaceView(this).apply {
            setEGLContextClientVersion(3)
            this@MainActivity.renderer=GameRenderer(Locomotion())
            setRenderer(this@MainActivity.renderer)
            renderMode=GLSurfaceView.RENDERMODE_CONTINUOUSLY
            setOnTouchListener { _, event ->
                val idx=event.actionIndex
                when(event.actionMasked) {
                    MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                        val id=event.getPointerId(idx)
                        pointerX[id]=event.getX(idx); pointerY[id]=event.getY(idx)
                        true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        for(i in 0 until event.pointerCount) {
                            val id=event.getPointerId(i)
                            val x=event.getX(i); val y=event.getY(i)
                            val px=pointerX[id] ?: x
                            val py=pointerY[id] ?: y
                            val dx=x-px; val dy=y-py
                            if(x < width*0.5f) renderer.sim.moveHand(true,dx,dy)
                            else renderer.sim.moveHand(false,dx,dy)
                            pointerX[id]=x; pointerY[id]=y
                        }
                        true
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_CANCEL -> {
                        pointerX.remove(event.getPointerId(idx)); pointerY.remove(event.getPointerId(idx)); true
                    }
                    else -> true
                }
            }
        }
        root.addView(surface)
        val hud=TextView(this).apply {
            text=if(gyro==null) "HEY YO SWING  •  TOUCH HANDS  •  NO GYROSCOPE" else "HEY YO SWING  •  LEFT/RIGHT: HANDS  •  GYROSCOPE: LOOK"
            setTextColor(Color.WHITE); textSize=12f; setPadding(20,16,20,16); gravity=Gravity.TOP
        }
        root.addView(hud)
        setContentView(root)
    }
    override fun onSensorChanged(event:SensorEvent) {
        if(event.sensor.type!=Sensor.TYPE_GYROSCOPE) return
        val now=event.timestamp
        if(lastGyroNs!=0L) {
            val dt=((now-lastGyroNs)/1_000_000_000f).coerceIn(0f,0.05f)
            // Device rotation around Y controls yaw; X controls pitch.
            renderer.sim.setLook(-event.values[1]*dt/0.004f,event.values[0]*dt/0.004f)
        }
        lastGyroNs=now
    }
    override fun onAccuracyChanged(sensor:Sensor?,accuracy:Int) = Unit
    override fun onResume() {
        super.onResume()
        if(::surface.isInitialized) surface.onResume()
        gyro?.let { sensors.registerListener(this,it,SensorManager.SENSOR_DELAY_GAME) }
    }
    override fun onPause() {
        sensors.unregisterListener(this)
        lastGyroNs=0L
        if(::surface.isInitialized) surface.onPause()
        super.onPause()
    }
}
