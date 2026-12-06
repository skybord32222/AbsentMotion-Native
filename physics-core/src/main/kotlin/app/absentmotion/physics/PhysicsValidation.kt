package app.absentmotion.physics

import kotlin.math.abs

object PhysicsLimits {
    const val MaxBodies = 64
    const val MaxSamples = 601
    const val MaxFps = 240
    const val MaxDimensionPx = 1_000_000.0
    const val MaxCoordinatePx = 10_000_000.0
    const val MinProxyExtentPx = 0.5
    const val MaxProxyExtentPx = 100_000.0
    const val MinWeight = 0.01
    const val MaxWeight = 100.0
    const val MaxInitialRotationDegrees = 1_000_000.0
}

object PhysicsValidation {
    fun validate(input: PhysicsInput): PhysicsValidationResult {
        val issues = ArrayList<PhysicsIssue>()
        fun issue(code: PhysicsIssueCode, field: String, id: Long? = null) { issues.add(PhysicsIssue(code, field, id)) }
        val frames = input.frames
        if (frames.startFrame < 0 || frames.endFrame < frames.startFrame) issue(PhysicsIssueCode.FrameRange, "frames")
        if (frames.fps !in 1..PhysicsLimits.MaxFps) issue(PhysicsIssueCode.FrameRate, "frames.fps")
        if (frames.sampleCount !in 1..PhysicsLimits.MaxSamples.toLong()) issue(PhysicsIssueCode.SampleBudget, "frames.samples")
        if (frames.startFrame >= 0 && frames.endFrame >= frames.startFrame && frames.fps in 1..PhysicsLimits.MaxFps &&
            (2L * frames.endFrame + 1L) * 500L / frames.fps > Int.MAX_VALUE) issue(PhysicsIssueCode.TimestampRange, "frames.endFrame")
        if (!inRange(input.sizePx.x, 1.0, PhysicsLimits.MaxDimensionPx) || !inRange(input.sizePx.y, 1.0, PhysicsLimits.MaxDimensionPx)) {
            issue(PhysicsIssueCode.WorldSize, "sizePx")
        }
        val s = input.settings
        if (!inRange(s.gravity.x, -3.0, 3.0) || !inRange(s.gravity.y, -3.0, 3.0)) issue(PhysicsIssueCode.Gravity, "settings.gravity")
        if (!inRange(s.gravityScale, 0.0, 5.0)) issue(PhysicsIssueCode.GravityScale, "settings.gravityScale")
        if (!inRange(s.restitution, 0.0, 1.0)) issue(PhysicsIssueCode.Restitution, "settings.restitution")
        if (!inRange(s.friction, 0.0, 1.0)) issue(PhysicsIssueCode.Friction, "settings.friction")
        if (!inRange(s.staticFriction, 0.0, 1.0)) issue(PhysicsIssueCode.StaticFriction, "settings.staticFriction")
        if (!inRange(s.airResistance, 0.0, 0.1)) issue(PhysicsIssueCode.AirResistance, "settings.airResistance")
        if (!inRange(s.timeScale, 0.0, 3.0)) issue(PhysicsIssueCode.TimeScale, "settings.timeScale")
        if (input.bodies.isEmpty()) issue(PhysicsIssueCode.EmptyBodies, "bodies")
        if (input.bodies.size > PhysicsLimits.MaxBodies) issue(PhysicsIssueCode.BodyBudget, "bodies")
        if (input.bodies.size in 1..PhysicsLimits.MaxBodies) {
            val ids = HashSet<Long>()
            for (body in input.bodies) {
                val id = body.layerId
                if (id <= 0) issue(PhysicsIssueCode.LayerId, "body.layerId", id)
                if (!ids.add(id)) issue(PhysicsIssueCode.DuplicateLayerId, "body.layerId", id)
                if (!coordinate(body.centerPx)) issue(PhysicsIssueCode.Center, "body.centerPx", id)
                if (!coordinate(body.anchorOffsetPx)) issue(PhysicsIssueCode.AnchorOffset, "body.anchorOffsetPx", id)
                if (!inRange(body.initialStoredRotationDegrees, -PhysicsLimits.MaxInitialRotationDegrees, PhysicsLimits.MaxInitialRotationDegrees)) {
                    issue(PhysicsIssueCode.Rotation, "body.initialStoredRotationDegrees", id)
                }
                if (!inRange(body.weight, PhysicsLimits.MinWeight, PhysicsLimits.MaxWeight)) issue(PhysicsIssueCode.Weight, "body.weight", id)
                val validProxy = when (val proxy = body.proxy) {
                    is CollisionProxy.Box -> extent(proxy.halfWidthPx) && extent(proxy.halfHeightPx)
                    is CollisionProxy.Circle -> extent(proxy.radiusPx)
                }
                if (!validProxy) issue(PhysicsIssueCode.Geometry, "body.proxy", id)
            }
            if (input.bodies.none { it.role == BodyRole.Dynamic }) issue(PhysicsIssueCode.NoDynamicBody, "bodies")
        }
        return PhysicsValidationResult(issues)
    }

    private fun inRange(value: Double, min: Double, max: Double): Boolean = value.isFinite() && value in min..max
    private fun coordinate(value: PhysicsVector): Boolean = value.finite && abs(value.x) <= PhysicsLimits.MaxCoordinatePx && abs(value.y) <= PhysicsLimits.MaxCoordinatePx
    private fun extent(value: Double): Boolean = inRange(value, PhysicsLimits.MinProxyExtentPx, PhysicsLimits.MaxProxyExtentPx)
}
