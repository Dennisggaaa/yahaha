package com.heyyo.swing

import kotlin.math.*

data class HandState(val position: Vec3, var target: Vec3, var touching: Boolean = false, var normal: Vec3 = Vec3(0f,1f,0f))
class Locomotion {
    val body = Vec3(0f, 1.2f, 0f)
    val velocity = Vec3()
    val left = HandState(Vec3(-0.22f,0.8f,-0.45f), Vec3(-0.22f,0.8f,-0.45f))
    val right = HandState(Vec3(0.22f,0.8f,-0.45f), Vec3(0.22f,0.8f,-0.45f))
    var yaw = 0f
    var pitch = 0f
    private var previousLeft = left.position.copy()
    private var previousRight = right.position.copy()
    private var leftWasTouching = false
    private var rightWasTouching = false
    private val releaseL = ArrayDeque<Vec3>()
    private val releaseR = ArrayDeque<Vec3>()

    fun setLook(dx: Float, dy: Float) {
        yaw += dx * 0.004f
        pitch = (pitch + dy * 0.004f).coerceIn(-1.35f,1.35f)
    }
    fun moveHand(isLeft: Boolean, dx: Float, dy: Float) {
        val h = if(isLeft) left else right
        val c=cos(yaw); val s=sin(yaw)
        h.target.x += (dx*c - dy*s) * 0.006f
        h.target.z += (-dx*s - dy*c) * 0.006f
        h.target.y += dy * 0.004f
    }
    fun fixedUpdate(dt: Float) {
        updateHand(left, true, dt)
        updateHand(right, false, dt)
        val supports = listOf(left,right).filter { it.touching }
        if(supports.isNotEmpty()) {
            val shifts=supports.map { Vec3.minus(it.position,it.target) }
            val shift=Vec3()
            shifts.forEach { shift.add(it) }
            shift.scale(1f/shifts.size)
            body.add(shift)
            velocity.set(Vec3())
        } else {
            velocity.y -= PhysicsConfig.GRAVITY*dt
            velocity.scale(PhysicsConfig.AIR_DRAG)
            body.add(velocity.copy().scale(dt))
        }
        // Ground plane collision: capsule bottom remains above y=0.
        val floor=PhysicsConfig.BODY_HEIGHT*0.5f
        if(body.y<floor) { body.y=floor; if(velocity.y<0f) velocity.y=0f }
        val speed=velocity.length()
        if(speed>PhysicsConfig.MAX_SPEED) velocity.scale(PhysicsConfig.MAX_SPEED/speed)
    }
    private fun updateHand(h: HandState, isLeft: Boolean, dt: Float) {
        val shoulder=Vec3(body.x + (if(isLeft) -1 else 1)*PhysicsConfig.SHOULDER_X, body.y+PhysicsConfig.HEAD_OFFSET_Y+PhysicsConfig.SHOULDER_Y, body.z)
        val offset=Vec3.minus(h.target,shoulder)
        val length=offset.length()
        if(length>PhysicsConfig.MAX_ARM_LENGTH) h.target=Vec3.plus(shoulder,offset.scale(PhysicsConfig.MAX_ARM_LENGTH/length))
        if(length<PhysicsConfig.MIN_ARM_LENGTH) h.target=Vec3.plus(shoulder,offset.normalize().scale(PhysicsConfig.MIN_ARM_LENGTH))
        h.touching=false
        // Continuous sphere sweep against the walkable ground plane.
        val target=h.target
        if(target.y-PhysicsConfig.HAND_RADIUS<=0f) {
            target.y=PhysicsConfig.HAND_RADIUS
            h.position.set(target); h.touching=true; h.normal=Vec3(0f,1f,0f)
        } else {
            h.position.set(target)
        }
        val prev=if(isLeft) previousLeft else previousRight
        val was=if(isLeft) leftWasTouching else rightWasTouching
        if(was && !h.touching) {
            val rel=Vec3.minus(h.target,prev)
            val impulse=rel.scale(-PhysicsConfig.JUMP_MULTIPLIER/dt)
            velocity.add(impulse)
        }
        prev.set(h.position)
        if(isLeft) leftWasTouching=h.touching else rightWasTouching=h.touching
    }
}
