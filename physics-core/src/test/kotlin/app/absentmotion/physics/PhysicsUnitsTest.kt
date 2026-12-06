package app.absentmotion.physics

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import org.junit.Assert.*
import org.junit.Test

class PhysicsUnitsTest {
    @Test fun screenAndSolverCoordinatesRoundTrip() {
        val point = PhysicsVector(-123.5, 987.25)
        val solver = PhysicsUnits.toSolverPoint(point)
        assertEquals(-1.235, solver.x, 1e-12)
        assertEquals(-9.8725, solver.y, 1e-12)
        val restored = PhysicsUnits.toScreenPoint(solver)
        assertEquals(point.x, restored.x, 1e-10)
        assertEquals(point.y, restored.y, 1e-10)
    }

    @Test fun defaultGravityPointsDownAtAThousandPixelsPerSecondSquared() {
        val solver = PhysicsUnits.solverGravity(WorldSettings())
        assertEquals(0.0, solver.x, 0.0)
        assertEquals(-10.0, solver.y, 0.0)
        assertEquals(1000.0, PhysicsUnits.toScreenPoint(solver).y, 0.0)
        val sideways = PhysicsUnits.solverGravity(WorldSettings(gravity = PhysicsVector(-2.0, -1.0), gravityScale = 0.5))
        assertEquals(-10.0, sideways.x, 0.0)
        assertEquals(5.0, sideways.y, 0.0)
    }

    @Test fun initialPosePreservesStartingRotationAndAnchorOffset() {
        val body = BodyInput(1, PhysicsVector(50.0, 60.0), CollisionProxy.Circle(10.0), anchorOffsetPx = PhysicsVector(15.0, -5.0), initialStoredRotationDegrees = 35.0)
        val pose = PhysicsUnits.layerPose(body, BodyPose(body.centerPx, 0.0))
        assertEquals(65.0, pose.locationPx.x, 1e-10)
        assertEquals(55.0, pose.locationPx.y, 1e-10)
        assertEquals(35.0, pose.storedRotationDegrees, 1e-10)
    }

    @Test fun counterclockwiseSolverMotionProducesClockwiseSignConversionOnce() {
        val body = BodyInput(1, PhysicsVector.Zero, CollisionProxy.Box(5.0, 5.0), anchorOffsetPx = PhysicsVector(10.0, 0.0), initialStoredRotationDegrees = 15.0)
        val pose = PhysicsUnits.layerPose(body, BodyPose(PhysicsVector(100.0, 100.0), PI / 2))
        assertEquals(100.0, pose.locationPx.x, 1e-10)
        assertEquals(90.0, pose.locationPx.y, 1e-10)
        assertEquals(-75.0, pose.storedRotationDegrees, 1e-10)
    }

    @Test fun anglesRemainContinuousAcrossMultipleTurnsInBothDirections() {
        for (direction in listOf(-1.0, 1.0)) {
            val unwrapper = AngleUnwrapper()
            for (i in 1..100) {
                val expected = direction * i * 0.4
                val wrapped = atan2(sin(expected), cos(expected))
                assertEquals(expected, unwrapper.advance(wrapped), 1e-10)
            }
        }
    }

    @Test fun invalidAngleDoesNotMutateTheUnwrapper() {
        val unwrapper = AngleUnwrapper(1.0)
        assertThrows(IllegalArgumentException::class.java) { unwrapper.advance(Double.NaN) }
        assertThrows(IllegalArgumentException::class.java) { unwrapper.advance(10.0) }
        assertEquals(1.0, unwrapper.angle, 0.0)
        assertEquals(1.5, unwrapper.advance(1.5), 0.0)
    }

    @Test fun nonfiniteAndOverflowingConversionsFailRatherThanReturnBadPoses() {
        assertThrows(IllegalArgumentException::class.java) { PhysicsUnits.toSolverPoint(PhysicsVector(Double.NaN, 0.0)) }
        assertThrows(IllegalArgumentException::class.java) { PhysicsUnits.toScreenPoint(PhysicsVector(Double.MAX_VALUE, 0.0)) }
        assertThrows(IllegalArgumentException::class.java) { PhysicsUnits.solverGravity(WorldSettings(gravityScale = Double.POSITIVE_INFINITY)) }
        val body = BodyInput(1, PhysicsVector.Zero, CollisionProxy.Circle(1.0))
        assertThrows(IllegalArgumentException::class.java) { PhysicsUnits.layerPose(body, BodyPose(PhysicsVector.Zero, Double.MAX_VALUE)) }
    }
}
