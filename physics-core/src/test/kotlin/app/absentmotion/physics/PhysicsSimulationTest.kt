package app.absentmotion.physics

import kotlin.math.abs
import org.junit.Assert.*
import org.junit.Test

class PhysicsSimulationTest {
    private val open = WorldWalls(false, false, false, false)
    private val floor = WorldWalls(false, true, false, false)
    private fun ball(id: Long = 1, x: Double = 200.0, y: Double = 100.0, radius: Double = 20.0) = BodyInput(id, PhysicsVector(x, y), CollisionProxy.Circle(radius))
    private fun settings() = WorldSettings(airResistance = 0.0, walls = open)
    private fun input(bodies: List<BodyInput> = listOf(ball()), frames: FrameRange = FrameRange(0, 120, 60), settings: WorldSettings = settings()) = PhysicsInput(PhysicsVector(400.0, 400.0), frames, bodies, settings)
    private fun calculate(input: PhysicsInput): PhysicsResult = when (val outcome = PhysicsSimulation.calculate(input)) {
        is PhysicsCalculation.Complete -> outcome.result
        else -> error("Unexpected calculation outcome: $outcome")
    }
    private fun PhysicsResult.track(id: Long = 1): List<PhysicsSample> = tracks.single { it.layerId == id }.samples

    @Test fun recordsActualInitialPoseAndNativeFrameGridBeforeAdvancing() {
        val body = ball(x = 123.45, y = 67.89).copy(anchorOffsetPx = PhysicsVector(15.0, -5.0), initialStoredRotationDegrees = 37.0)
        val result = calculate(input(listOf(body), FrameRange(10, 70, 60)))
        val samples = result.track()
        assertEquals(61, samples.size)
        assertEquals(BodyPose(body.centerPx, 0.0), samples.first().pose)
        assertEquals((10..70).toList(), samples.map { it.frame })
        assertEquals(PhysicsClock.sampleTimes(result.frames), samples.map { it.timeMs })
        val layer = PhysicsUnits.layerPose(body, samples.first().pose)
        assertEquals(138.45, layer.locationPx.x, 1e-10)
        assertEquals(62.89, layer.locationPx.y, 1e-10)
        assertEquals(37.0, layer.storedRotationDegrees, 1e-10)
        assertTrue(samples[60].pose.centerPx.y > body.centerPx.y + 500.0)
    }

    @Test fun zeroGravityDoesNotInventVelocityOrDecorativeSpin() {
        val result = calculate(input(settings = settings().copy(gravity = PhysicsVector.Zero)))
        for (sample in result.track()) {
            assertEquals(200.0, sample.pose.centerPx.x, 1e-10)
            assertEquals(100.0, sample.pose.centerPx.y, 1e-10)
            assertEquals(0.0, sample.pose.solverAngleRadians, 1e-10)
        }
    }

    @Test fun zeroTimeScalePreservesExactPosesAndFullOutputGrid() {
        val request = input(settings = settings().copy(timeScale = 0.0))
        val result = calculate(request)
        assertEquals(121, result.track().size)
        assertEquals(1, result.track().map { it.pose }.distinct().size)
        assertEquals(PhysicsClock.sampleTimes(request.frames), result.track().map { it.timeMs })
    }

    @Test fun substepsAndTimeScaleAdvancePhysicalTimeNotOutputTimestamps() {
        val a = calculate(input(frames = FrameRange(0, 60, 60))).track().last().pose
        val b = calculate(input(frames = FrameRange(0, 30, 60), settings = settings().copy(timeScale = 2.0)))
        val c = calculate(input(frames = FrameRange(0, 1, 1))).track().last().pose
        assertEquals(a.centerPx.y, b.track().last().pose.centerPx.y, 1e-8)
        assertEquals(a.centerPx.y, c.centerPx.y, 1e-8)
        assertEquals(508, b.track().last().timeMs)
        assertTrue(a.centerPx.y in 600.0..620.0)
    }

    @Test fun twoDynamicBodiesActuallyCollideRatherThanPassThroughEachOther() {
        val s = settings().copy(restitution = 1.0, walls = floor)
        val together = calculate(input(listOf(ball(), ball(2, y = 380.0)), settings = s))
        val alone = calculate(input(settings = s))
        assertTrue(together.track().maxOf { it.pose.centerPx.y } < 350.0)
        assertTrue(alone.track().maxOf { it.pose.centerPx.y } > 370.0)
        assertTrue(together.track(2).all { it.pose.centerPx.y <= 382.0 })
    }

    @Test fun staticObstacleMakesOffCenterContactGenerateRealAngularMotion() {
        val falling = BodyInput(1, PhysicsVector(160.0, 80.0), CollisionProxy.Box(40.0, 20.0))
        val obstacle = BodyInput(2, PhysicsVector(220.0, 250.0), CollisionProxy.Box(30.0, 10.0), role = BodyRole.Static)
        val result = calculate(input(listOf(falling, obstacle), FrameRange(0, 180, 60)))
        assertEquals(listOf(1L), result.tracks.map { it.layerId })
        assertTrue(result.track().any { abs(it.pose.solverAngleRadians) > 0.05 })
        assertTrue(result.track().all { it.pose.centerPx.finite && it.pose.solverAngleRadians.isFinite() })
    }

    @Test fun multiTurnTumblingDoesNotJumpBackAtWrappedAngleBoundaries() {
        val falling = BodyInput(1, PhysicsVector(160.0, 80.0), CollisionProxy.Box(40.0, 20.0))
        val obstacle = BodyInput(2, PhysicsVector(220.0, 250.0), CollisionProxy.Box(30.0, 10.0), role = BodyRole.Static)
        val samples = calculate(input(listOf(falling, obstacle), FrameRange(0, 600, 30))).track()
        val angles = samples.map { it.pose.solverAngleRadians }
        assertTrue(angles.max() - angles.min() > 2.0 * kotlin.math.PI)
        assertTrue(angles.zipWithNext().all { (a, b) -> abs(b - a) < kotlin.math.PI })
    }

    @Test fun multipleBoxesSettleIntoAStackOnARealFloor() {
        val bodies = listOf(80.0, 140.0, 200.0).mapIndexed { i, y -> BodyInput(i.toLong() + 1, PhysicsVector(200.0, y), CollisionProxy.Box(20.0, 20.0)) }
        val result = calculate(input(bodies, FrameRange(0, 300, 60), settings().copy(restitution = 0.0, friction = 1.0, staticFriction = 1.0, walls = floor)))
        val ys = result.tracks.map { it.samples.last().pose.centerPx.y }.sorted()
        assertEquals(300.0, ys[0], 4.0)
        assertEquals(340.0, ys[1], 4.0)
        assertEquals(380.0, ys[2], 4.0)
    }

    @Test fun eachWallIsAnIndependentColliderNotAPositionClamp() {
        val directions = listOf(PhysicsVector(1.0, 0.0), PhysicsVector(-1.0, 0.0), PhysicsVector(0.0, 1.0), PhysicsVector(0.0, -1.0))
        val wallSettings = listOf(WorldWalls(false, false, false, true), WorldWalls(false, false, true, false), floor, WorldWalls(true, false, false, false))
        for (i in directions.indices) {
            val body = ball(y = 200.0, radius = 10.0)
            val s = settings().copy(gravity = directions[i], restitution = 0.0)
            val bounded = calculate(input(listOf(body), settings = s.copy(walls = wallSettings[i]))).track().last().pose.centerPx
            val unbounded = calculate(input(listOf(body), settings = s)).track().last().pose.centerPx
            val positive = i == 0 || i == 2
            val boundedAxis = if (i < 2) bounded.x else bounded.y
            val unboundedAxis = if (i < 2) unbounded.x else unbounded.y
            assertTrue(boundedAxis in 8.0..392.0)
            assertTrue(if (positive) unboundedAxis > 500.0 else unboundedAxis < -100.0)
        }
    }

    @Test fun bounceAndWeightAffectTheActualCollisionTrajectory() {
        fun run(bounce: Double, weight: Double) = calculate(input(listOf(ball().copy(weight = weight)), settings = settings().copy(restitution = bounce, walls = floor))).track().drop(70).minOf { it.pose.centerPx.y }
        assertTrue(run(0.0, 1.0) > 370.0)
        assertTrue(run(0.9, 1.0) < 300.0)
        assertTrue(run(1.0, 0.25) < run(1.0, 4.0) - 40.0)
    }

    @Test fun airResistanceAndWeightAffectMotionWithoutChangingGravity() {
        fun run(weight: Double, air: Double) = calculate(input(listOf(ball().copy(weight = weight)), FrameRange(0, 60, 60), settings().copy(airResistance = air))).track().last().pose.centerPx.y
        assertEquals(run(1.0, 0.0), run(4.0, 0.0), 1e-8)
        assertTrue(run(1.0, 0.05) < run(4.0, 0.05) - 50.0)
    }

    @Test fun staticAndSlidingFrictionAreNotInertControls() {
        val body = BodyInput(1, PhysicsVector(200.0, 390.0), CollisionProxy.Box(20.0, 10.0))
        fun run(gx: Double, sliding: Double, sticking: Double) = calculate(input(listOf(body), FrameRange(0, 60, 60), settings().copy(gravity = PhysicsVector(gx, 1.0), friction = sliding, staticFriction = sticking, restitution = 0.0, walls = floor))).track().last().pose.centerPx.x
        assertTrue(run(0.05, 0.0, 0.0) > run(0.05, 0.0, 1.0) + 10.0)
        assertTrue(run(0.5, 0.0, 0.0) > run(0.5, 1.0, 0.0) + 50.0)
    }

    @Test fun resultsAreRepeatableAndIndependentOfSelectionOrder() {
        val bodies = listOf(ball(7, x = 210.0, y = 200.0), ball(2, x = 200.0), BodyInput(4, PhysicsVector(180.0, 260.0), CollisionProxy.Box(30.0, 15.0)))
        val s = settings().copy(walls = floor, restitution = 0.3)
        val first = calculate(input(bodies, settings = s))
        assertEquals(listOf(2L, 4L, 7L), first.tracks.map { it.layerId })
        assertEquals(first, calculate(input(bodies.reversed(), settings = s)))
        assertEquals(first, calculate(input(bodies, settings = s)))
    }

    @Test fun maximumBodyAndSampleBudgetsProduceCompleteTracks() {
        val bodies = (1L..64L).map { ball(it, x = it * 5.0) }
        val result = calculate(input(bodies, FrameRange(0, 600, 240), settings().copy(timeScale = 0.0)))
        assertEquals(64, result.tracks.size)
        assertTrue(result.tracks.all { it.samples.size == 601 })
    }

    @Test fun maximumBudgetsAlsoWorkThroughTheActualWorldStepper() {
        val bodies = (1L..64L).map { ball(it, x = 50.0 + it * 50.0, radius = 10.0) }
        val result = calculate(input(bodies, FrameRange(0, 600, 240), settings().copy(gravity = PhysicsVector.Zero)))
        assertEquals(64, result.tracks.size)
        assertTrue(result.tracks.all { it.samples.size == 601 && it.samples.all { sample -> sample.pose.centerPx.finite } })
    }

    @Test fun aSingleFrameReturnsOnlyTheUnadvancedInitialPose() {
        val request = input(frames = FrameRange(42, 42, 60))
        val track = calculate(request).track()
        assertEquals(listOf(PhysicsSample(42, PhysicsClock.frameCenterMs(42, 60), BodyPose(request.bodies.single().centerPx, 0.0))), track)
    }

    @Test fun invalidRequestsNeverReturnAPartialCalculation() {
        assertTrue(PhysicsSimulation.calculate(input(frames = FrameRange(0, 601, 60))) is PhysicsCalculation.InvalidInput)
        assertTrue(PhysicsSimulation.calculate(input(bodies = (1L..65L).map { ball(it) })) is PhysicsCalculation.InvalidInput)
        assertTrue(PhysicsSimulation.calculate(input(settings = settings().copy(restitution = Double.NaN))) is PhysicsCalculation.InvalidInput)
        assertTrue(PhysicsSimulation.calculate(input(bodies = emptyList())) is PhysicsCalculation.InvalidInput)
    }

    @Test fun movementOutsideNativePositionBudgetIsAFailureNotClippedTracks() {
        val outcome = PhysicsSimulation.calculate(input(listOf(ball(y = 9_999_999.0)), FrameRange(0, 10, 60)))
        assertEquals(PhysicsCalculation.Failed(SimulationFailure.PositionLimit, 1), outcome)
    }
}
