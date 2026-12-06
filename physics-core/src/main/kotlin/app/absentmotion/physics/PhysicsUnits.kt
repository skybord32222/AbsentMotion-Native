package app.absentmotion.physics

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object PhysicsUnits {
    const val PixelsPerMeter = 100.0
    const val DefaultDensityKgPerSquareMeter = 10.0
    const val GravityMetersPerSecondSquared = 10.0

    fun toSolverPoint(screenPx: PhysicsVector): PhysicsVector {
        require(screenPx.finite)
        return PhysicsVector(screenPx.x / PixelsPerMeter, -screenPx.y / PixelsPerMeter)
    }

    fun toScreenPoint(solverMeters: PhysicsVector): PhysicsVector {
        require(solverMeters.finite)
        return PhysicsVector(solverMeters.x * PixelsPerMeter, -solverMeters.y * PixelsPerMeter).also { require(it.finite) }
    }

    fun solverGravity(settings: WorldSettings): PhysicsVector {
        require(settings.gravity.finite && settings.gravityScale.isFinite() && settings.gravityScale >= 0.0)
        return PhysicsVector(
            settings.gravity.x * settings.gravityScale * GravityMetersPerSecondSquared,
            -settings.gravity.y * settings.gravityScale * GravityMetersPerSecondSquared,
        ).also { require(it.finite) }
    }

    fun layerPose(body: BodyInput, pose: BodyPose): LayerPose {
        require(body.anchorOffsetPx.finite && body.initialStoredRotationDegrees.isFinite())
        require(pose.centerPx.finite && pose.solverAngleRadians.isFinite())
        val delta = -pose.solverAngleRadians
        val c = cos(delta)
        val s = sin(delta)
        val offset = body.anchorOffsetPx
        return LayerPose(
            PhysicsVector(pose.centerPx.x + offset.x * c - offset.y * s, pose.centerPx.y + offset.x * s + offset.y * c),
            body.initialStoredRotationDegrees + Math.toDegrees(delta),
        ).also { require(it.locationPx.finite && it.storedRotationDegrees.isFinite()) }
    }
}

class AngleUnwrapper(initialAngle: Double = 0.0) {
    private var previous = initialAngle
    var angle: Double = initialAngle
        private set

    init {
        require(initialAngle.isFinite() && initialAngle in -PI..PI)
    }

    fun advance(wrappedAngle: Double): Double {
        require(wrappedAngle.isFinite() && wrappedAngle in -PI..PI)
        var delta = wrappedAngle - previous
        if (delta > PI) delta -= 2.0 * PI
        if (delta < -PI) delta += 2.0 * PI
        val next = angle + delta
        require(next.isFinite())
        previous = wrappedAngle
        angle = next
        return next
    }
}
