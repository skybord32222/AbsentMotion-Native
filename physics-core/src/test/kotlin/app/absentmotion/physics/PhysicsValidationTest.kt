package app.absentmotion.physics

import org.junit.Assert.*
import org.junit.Test

class PhysicsValidationTest {
    private fun body(id: Long = 1L) = BodyInput(id, PhysicsVector(300.0, 200.0), CollisionProxy.Box(20.0, 30.0))
    private fun input(
        frames: FrameRange = FrameRange(0, 60, 60),
        bodies: List<BodyInput> = listOf(body()),
        settings: WorldSettings = WorldSettings(),
        size: PhysicsVector = PhysicsVector(1920.0, 1080.0),
    ) = PhysicsInput(size, frames, bodies, settings)
    private fun codes(value: PhysicsInput) = PhysicsValidation.validate(value).issues.map { it.code }.toSet()
    private fun rejects(value: PhysicsInput, code: PhysicsIssueCode) { assertTrue("Missing $code in ${codes(value)}", code in codes(value)) }

    @Test fun ordinaryAndExactBudgetBoundaryInputsPass() {
        assertTrue(PhysicsValidation.validate(input()).valid)
        assertTrue(PhysicsValidation.validate(input(frames = FrameRange(0, 600, 240), bodies = (1L..64L).map(::body))).valid)
        assertTrue(PhysicsValidation.validate(input(settings = WorldSettings(timeScale = 0.0, gravityScale = 0.0))).valid)
    }

    @Test fun frameRangesRatesAndNativeMillisecondOverflowAreRejected() {
        rejects(input(frames = FrameRange(-1, 0, 30)), PhysicsIssueCode.FrameRange)
        rejects(input(frames = FrameRange(10, 9, 30)), PhysicsIssueCode.FrameRange)
        rejects(input(frames = FrameRange(0, 0, 0)), PhysicsIssueCode.FrameRate)
        rejects(input(frames = FrameRange(0, 0, 241)), PhysicsIssueCode.FrameRate)
        rejects(input(frames = FrameRange(0, 601, 30)), PhysicsIssueCode.SampleBudget)
        rejects(input(frames = FrameRange(Int.MAX_VALUE - 600, Int.MAX_VALUE, 1)), PhysicsIssueCode.TimestampRange)
        rejects(input(frames = FrameRange(Int.MIN_VALUE, Int.MAX_VALUE, 60)), PhysicsIssueCode.SampleBudget)
    }

    @Test fun invalidBodySetsAndIdsAreNotSilentlyFiltered() {
        rejects(input(bodies = emptyList()), PhysicsIssueCode.EmptyBodies)
        rejects(input(bodies = (1L..65L).map(::body)), PhysicsIssueCode.BodyBudget)
        rejects(input(bodies = listOf(body(1), body(1))), PhysicsIssueCode.DuplicateLayerId)
        rejects(input(bodies = listOf(body(0))), PhysicsIssueCode.LayerId)
        rejects(input(bodies = listOf(body(-1))), PhysicsIssueCode.LayerId)
        rejects(input(bodies = listOf(body().copy(role = BodyRole.Static))), PhysicsIssueCode.NoDynamicBody)
    }

    @Test fun invalidGeometryAndEveryNonfiniteNumericBodyInputAreRejected() {
        for (value in listOf(Double.NaN, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY)) {
            rejects(input(bodies = listOf(body().copy(centerPx = PhysicsVector(value, 1.0)))), PhysicsIssueCode.Center)
            rejects(input(bodies = listOf(body().copy(anchorOffsetPx = PhysicsVector(1.0, value)))), PhysicsIssueCode.AnchorOffset)
            rejects(input(bodies = listOf(body().copy(initialStoredRotationDegrees = value))), PhysicsIssueCode.Rotation)
            rejects(input(bodies = listOf(body().copy(weight = value))), PhysicsIssueCode.Weight)
            rejects(input(bodies = listOf(body().copy(proxy = CollisionProxy.Circle(value)))), PhysicsIssueCode.Geometry)
        }
        for (value in listOf(-1.0, 0.0, 0.49, 100_001.0)) {
            rejects(input(bodies = listOf(body().copy(proxy = CollisionProxy.Box(10.0, value)))), PhysicsIssueCode.Geometry)
        }
        rejects(input(bodies = listOf(body().copy(weight = 0.0))), PhysicsIssueCode.Weight)
        rejects(input(bodies = listOf(body().copy(centerPx = PhysicsVector(10_000_001.0, 0.0)))), PhysicsIssueCode.Center)
        rejects(input(bodies = listOf(body().copy(initialStoredRotationDegrees = 1_000_001.0))), PhysicsIssueCode.Rotation)
        rejects(input(size = PhysicsVector(0.0, 1080.0)), PhysicsIssueCode.WorldSize)
        rejects(input(size = PhysicsVector(1920.0, Double.NaN)), PhysicsIssueCode.WorldSize)
    }

    @Test fun settingsReturnTypedIssuesForNonfiniteAndOutOfRangeValues() {
        for (value in listOf(Double.NaN, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY)) {
            rejects(input(settings = WorldSettings(gravity = PhysicsVector(value, 0.0))), PhysicsIssueCode.Gravity)
            rejects(input(settings = WorldSettings(gravityScale = value)), PhysicsIssueCode.GravityScale)
            rejects(input(settings = WorldSettings(restitution = value)), PhysicsIssueCode.Restitution)
            rejects(input(settings = WorldSettings(friction = value)), PhysicsIssueCode.Friction)
            rejects(input(settings = WorldSettings(staticFriction = value)), PhysicsIssueCode.StaticFriction)
            rejects(input(settings = WorldSettings(airResistance = value)), PhysicsIssueCode.AirResistance)
            rejects(input(settings = WorldSettings(timeScale = value)), PhysicsIssueCode.TimeScale)
        }
        rejects(input(settings = WorldSettings(gravity = PhysicsVector(-3.1, 0.0))), PhysicsIssueCode.Gravity)
        rejects(input(settings = WorldSettings(gravityScale = -1.0)), PhysicsIssueCode.GravityScale)
        rejects(input(settings = WorldSettings(restitution = 1.1)), PhysicsIssueCode.Restitution)
        rejects(input(settings = WorldSettings(friction = -0.1)), PhysicsIssueCode.Friction)
        rejects(input(settings = WorldSettings(staticFriction = 1.1)), PhysicsIssueCode.StaticFriction)
        rejects(input(settings = WorldSettings(airResistance = 0.11)), PhysicsIssueCode.AirResistance)
        rejects(input(settings = WorldSettings(timeScale = 3.1)), PhysicsIssueCode.TimeScale)
    }

    @Test fun bodyIssuesRetainTheNativeLayerIdentity() {
        val result = PhysicsValidation.validate(input(bodies = listOf(body(42).copy(weight = -1.0))))
        assertEquals(listOf(PhysicsIssue(PhysicsIssueCode.Weight, "body.weight", 42L)), result.issues)
    }
}
