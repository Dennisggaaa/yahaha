package com.heyyo.swing

import org.junit.Assert.*
import org.junit.Test

class LocomotionTest {
    @Test fun fixedStepKeepsPlayerAboveFloor() {
        val game=Locomotion()
        repeat(600) { game.fixedUpdate(PhysicsConfig.FIXED_DT) }
        assertTrue(game.body.y >= PhysicsConfig.BODY_HEIGHT*0.5f)
    }
    @Test fun lookPitchIsClamped() {
        val game=Locomotion()
        game.setLook(0f,100000f)
        assertTrue(game.pitch <= 1.35f)
        assertTrue(game.pitch >= -1.35f)
    }
    @Test fun armTargetIsBounded() {
        val game=Locomotion()
        repeat(100) { game.moveHand(true,1000f,0f); game.fixedUpdate(PhysicsConfig.FIXED_DT) }
        val shoulder=Vec3(game.body.x-PhysicsConfig.SHOULDER_X,game.body.y+PhysicsConfig.HEAD_OFFSET_Y+PhysicsConfig.SHOULDER_Y,game.body.z)
        assertTrue(Vec3.minus(game.left.target,shoulder).length() <= PhysicsConfig.MAX_ARM_LENGTH+0.001f)
    }
}
