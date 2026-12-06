package app.absentmotion.physics

import kotlin.math.PI
import kotlin.math.abs
import org.dyn4j.dynamics.Body
import org.dyn4j.geometry.Convex
import org.dyn4j.geometry.Geometry
import org.dyn4j.geometry.MassType
import org.dyn4j.world.World

object PhysicsSimulation {
    private class RuntimeBody(val input: BodyInput, val body: Body) {
        val angle = AngleUnwrapper()
        val samples = ArrayList<PhysicsSample>()
    }

    fun calculate(input: PhysicsInput, isCancelled: () -> Boolean = { false }): PhysicsCalculation {
        fun cancelled(): Boolean = Thread.currentThread().isInterrupted || isCancelled()
        if (cancelled()) return PhysicsCalculation.Cancelled
        val validation = PhysicsValidation.validate(input)
        if (!validation.valid) return PhysicsCalculation.InvalidInput(validation.issues)
        val times = PhysicsClock.sampleTimes(input.frames)
        val ordered = input.bodies.sortedBy { it.layerId }
        if (input.settings.timeScale == 0.0) {
            val tracks = ArrayList<PoseTrack>()
            for (body in ordered.filter { it.role == BodyRole.Dynamic }) {
                val samples = ArrayList<PhysicsSample>()
                for ((index, ms) in times.withIndex()) {
                    if (cancelled()) return PhysicsCalculation.Cancelled
                    samples.add(PhysicsSample(input.frames.startFrame + index, ms, BodyPose(body.centerPx, 0.0)))
                }
                tracks.add(PoseTrack(body.layerId, samples))
            }
            val result = PhysicsResult(input.frames, tracks)
            return if (cancelled()) PhysicsCalculation.Cancelled else PhysicsCalculation.Complete(result)
        }
        val world = World<Body>()
        val materials = ContactMaterialPolicy(input.settings)
        val runtime = ArrayList<RuntimeBody>()
        try {
            world.gravity = PhysicsUnits.solverGravity(input.settings).let { org.dyn4j.geometry.Vector2(it.x, it.y) }
            world.valueMixer = MaterialPolicy.mixer
            world.settings.isAtRestDetectionEnabled = false
            world.settings.maximumTranslation = 1000.0
            world.settings.maximumRotation = PI / 2.0
            world.settings.velocityConstraintSolverIterations = 8
            world.settings.positionConstraintSolverIterations = 4
            world.addContactListener(materials)
        } catch (_: IllegalArgumentException) {
            return PhysicsCalculation.Failed(SimulationFailure.BackendRejected)
        }
        for (body in ordered) {
            if (cancelled()) return PhysicsCalculation.Cancelled
            try {
                val made = makeBody(body, input.settings)
                world.addBody(made)
                if (body.role == BodyRole.Dynamic) runtime.add(RuntimeBody(body, made))
            } catch (_: IllegalArgumentException) {
                return PhysicsCalculation.Failed(SimulationFailure.BackendRejected, body.layerId)
            }
        }
        try {
            addWalls(world, input)
        } catch (_: IllegalArgumentException) {
            return PhysicsCalculation.Failed(SimulationFailure.BackendRejected)
        }
        for (body in runtime) {
            body.samples.add(PhysicsSample(input.frames.startFrame, times.first(), BodyPose(body.input.centerPx, 0.0)))
        }
        val steps = PhysicsClock.substeps(input.frames.fps, input.settings.timeScale)
        for (sample in 1 until times.size) {
            for (step in 0 until steps.count) {
                if (cancelled()) return PhysicsCalculation.Cancelled
                for (body in runtime) {
                    val retention = MaterialPolicy.retention(input.settings.airResistance, body.input.weight, steps.seconds)
                    body.body.linearVelocity.multiply(retention)
                    body.body.angularVelocity *= retention
                }
                materials.beforeStep()
                try {
                    world.step(1, steps.seconds)
                } catch (_: IllegalArgumentException) {
                    return PhysicsCalculation.Failed(SimulationFailure.BackendRejected)
                } catch (_: ArithmeticException) {
                    return PhysicsCalculation.Failed(SimulationFailure.NonFiniteState)
                }
                materials.afterStep()
                for (body in runtime) {
                    val point = body.body.worldCenter
                    val velocity = body.body.linearVelocity
                    val angle = body.body.transform.rotationAngle
                    if (!point.x.isFinite() || !point.y.isFinite() || !velocity.x.isFinite() || !velocity.y.isFinite() || !body.body.angularVelocity.isFinite()) {
                        return PhysicsCalculation.Failed(SimulationFailure.NonFiniteState, body.input.layerId)
                    }
                    if (abs(point.x * PhysicsUnits.PixelsPerMeter) > PhysicsLimits.MaxCoordinatePx || abs(point.y * PhysicsUnits.PixelsPerMeter) > PhysicsLimits.MaxCoordinatePx) {
                        return PhysicsCalculation.Failed(SimulationFailure.PositionLimit, body.input.layerId)
                    }
                    if (!angle.isFinite() || angle !in -PI..PI) return PhysicsCalculation.Failed(SimulationFailure.InvalidAngle, body.input.layerId)
                    body.angle.advance(angle)
                }
            }
            for (body in runtime) {
                val point = body.body.worldCenter
                val pose = BodyPose(PhysicsUnits.toScreenPoint(PhysicsVector(point.x, point.y)), body.angle.angle)
                body.samples.add(PhysicsSample(input.frames.startFrame + sample, times[sample], pose))
            }
        }
        val tracks = ArrayList<PoseTrack>()
        for (body in runtime) {
            if (cancelled()) return PhysicsCalculation.Cancelled
            tracks.add(PoseTrack(body.input.layerId, body.samples))
        }
        val result = PhysicsResult(input.frames, tracks)
        return if (cancelled()) PhysicsCalculation.Cancelled else PhysicsCalculation.Complete(result)
    }

    private fun makeBody(input: BodyInput, settings: WorldSettings): Body {
        val shape: Convex = when (val proxy = input.proxy) {
            is CollisionProxy.Box -> Geometry.createRectangle(proxy.halfWidthPx * 2.0 / PhysicsUnits.PixelsPerMeter, proxy.halfHeightPx * 2.0 / PhysicsUnits.PixelsPerMeter)
            is CollisionProxy.Circle -> Geometry.createCircle(proxy.radiusPx / PhysicsUnits.PixelsPerMeter)
        }
        return Body().also { body ->
            body.userData = PhysicsBodyTag(input.layerId)
            val fixture = body.addFixture(shape)
            fixture.density = input.weight * PhysicsUnits.DefaultDensityKgPerSquareMeter
            fixture.restitution = if (input.role == BodyRole.Static) 0.0 else MaterialPolicy.restitution(settings.restitution, input.weight)
            fixture.friction = settings.friction
            fixture.restitutionVelocity = 0.0
            body.setMass(if (input.role == BodyRole.Static) MassType.INFINITE else MassType.NORMAL)
            body.linearDamping = 0.0
            body.angularDamping = 0.0
            body.isAtRestDetectionEnabled = false
            body.isBullet = input.role == BodyRole.Dynamic
            val at = PhysicsUnits.toSolverPoint(input.centerPx)
            body.translate(at.x, at.y)
        }
    }

    private fun addWalls(world: World<Body>, input: PhysicsInput) {
        val w = input.sizePx.x / PhysicsUnits.PixelsPerMeter
        val h = input.sizePx.y / PhysicsUnits.PixelsPerMeter
        fun wall(id: Long, width: Double, height: Double, x: Double, y: Double) {
            val body = Body()
            body.userData = PhysicsBodyTag(id)
            body.addFixture(Geometry.createRectangle(width, height)).also {
                it.friction = input.settings.friction
                it.restitution = 0.0
                it.restitutionVelocity = 0.0
            }
            body.setMass(MassType.INFINITE)
            body.translate(x, y)
            world.addBody(body)
        }
        val walls = input.settings.walls
        if (walls.top) wall(-1, w + 2.0, 1.0, w / 2.0, 0.5)
        if (walls.bottom) wall(-2, w + 2.0, 1.0, w / 2.0, -h - 0.5)
        if (walls.left) wall(-3, 1.0, h + 2.0, -0.5, -h / 2.0)
        if (walls.right) wall(-4, 1.0, h + 2.0, w + 0.5, -h / 2.0)
    }
}
