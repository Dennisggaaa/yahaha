package com.heyyo.swing

import kotlin.math.sqrt

data class Vec3(var x: Float = 0f, var y: Float = 0f, var z: Float = 0f) {
    fun set(a: Vec3): Vec3 { x=a.x; y=a.y; z=a.z; return this }
    fun add(a: Vec3): Vec3 { x+=a.x; y+=a.y; z+=a.z; return this }
    fun sub(a: Vec3): Vec3 { x-=a.x; y-=a.y; z-=a.z; return this }
    fun scale(s: Float): Vec3 { x*=s; y*=s; z*=s; return this }
    fun length(): Float = sqrt(x*x+y*y+z*z)
    fun normalize(): Vec3 { val l=length(); if(l>1e-7f) scale(1f/l); return this }
    fun copy() = Vec3(x,y,z)
    companion object {
        fun minus(a: Vec3,b: Vec3)=Vec3(a.x-b.x,a.y-b.y,a.z-b.z)
        fun plus(a: Vec3,b: Vec3)=Vec3(a.x+b.x,a.y+b.y,a.z+b.z)
        fun dot(a: Vec3,b: Vec3)=a.x*b.x+a.y*b.y+a.z*b.z
    }
}
