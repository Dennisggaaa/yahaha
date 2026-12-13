package com.heyyo.swing

object PhysicsConfig {
    const val PHYSICS_HZ = 60
    const val FIXED_DT = 1f / PHYSICS_HZ
    const val MAX_FRAME_DT = 0.1f
    const val MAX_STEPS = 5
    const val GRAVITY = 9.81f
    const val BODY_RADIUS = 0.25f
    const val BODY_HEIGHT = 0.9f
    const val HEAD_OFFSET_Y = 0.30f
    const val HAND_RADIUS = 0.10f
    const val SHOULDER_X = 0.22f
    const val SHOULDER_Y = -0.22f
    const val MAX_ARM_LENGTH = 1.35f
    const val MIN_ARM_LENGTH = 0.15f
    const val MAX_SPEED = 14f
    const val MAX_JUMP_SPEED = 9f
    const val JUMP_MULTIPLIER = 1.1f
    const val AIR_DRAG = 0.985f
    const val SKIN = 0.005f
}
