package app.absentmotion.physics

import java.util.Collections

internal fun <T> frozenList(values: Collection<T>): List<T> = Collections.unmodifiableList(ArrayList(values))

data class PhysicsVector(val x: Double, val y: Double) {
    val finite: Boolean get() = x.isFinite() && y.isFinite()

    companion object {
        val Zero = PhysicsVector(0.0, 0.0)
    }
}

enum class BodyRole { Dynamic, Static }

sealed interface CollisionProxy {
    data class Box(val halfWidthPx: Double, val halfHeightPx: Double) : CollisionProxy
    data class Circle(val radiusPx: Double) : CollisionProxy
}

data class WorldWalls(
    val top: Boolean = true,
    val bottom: Boolean = true,
    val left: Boolean = true,
    val right: Boolean = true,
)

data class WorldSettings(
    val gravity: PhysicsVector = PhysicsVector(0.0, 1.0),
    val gravityScale: Double = 1.0,
    val restitution: Double = 0.6,
    val friction: Double = 0.3,
    val staticFriction: Double = 0.5,
    val airResistance: Double = 0.01,
    val timeScale: Double = 1.0,
    val walls: WorldWalls = WorldWalls(),
)

data class FrameRange(val startFrame: Int, val endFrame: Int, val fps: Int) {
    val sampleCount: Long get() = endFrame.toLong() - startFrame + 1L
}

data class BodyInput(
    val layerId: Long,
    val centerPx: PhysicsVector,
    val proxy: CollisionProxy,
    val role: BodyRole = BodyRole.Dynamic,
    val weight: Double = 1.0,
    val anchorOffsetPx: PhysicsVector = PhysicsVector.Zero,
    val initialStoredRotationDegrees: Double = 0.0,
)

class PhysicsInput(
    val sizePx: PhysicsVector,
    val frames: FrameRange,
    bodies: Collection<BodyInput>,
    val settings: WorldSettings = WorldSettings(),
) {
    val bodies: List<BodyInput> = frozenList(bodies)
}

data class BodyPose(val centerPx: PhysicsVector, val solverAngleRadians: Double)

data class LayerPose(val locationPx: PhysicsVector, val storedRotationDegrees: Double)

data class PhysicsSample(val frame: Int, val timeMs: Int, val pose: BodyPose)

class PoseTrack(val layerId: Long, samples: Collection<PhysicsSample>) {
    val samples: List<PhysicsSample> = frozenList(samples)

    override fun equals(other: Any?): Boolean = other is PoseTrack && layerId == other.layerId && samples == other.samples
    override fun hashCode(): Int = 31 * layerId.hashCode() + samples.hashCode()
    override fun toString(): String = "PoseTrack(layerId=$layerId, samples=$samples)"
}

class PhysicsResult(val frames: FrameRange, tracks: Collection<PoseTrack>) {
    val tracks: List<PoseTrack> = frozenList(tracks)

    override fun equals(other: Any?): Boolean = other is PhysicsResult && frames == other.frames && tracks == other.tracks
    override fun hashCode(): Int = 31 * frames.hashCode() + tracks.hashCode()
}

enum class PhysicsIssueCode {
    FrameRange, FrameRate, SampleBudget, TimestampRange, WorldSize, BodyBudget, EmptyBodies,
    NoDynamicBody, LayerId, DuplicateLayerId, Center, AnchorOffset, Rotation, Geometry, Weight,
    Gravity, GravityScale, Restitution, Friction, StaticFriction, AirResistance, TimeScale,
}

data class PhysicsIssue(val code: PhysicsIssueCode, val field: String, val layerId: Long? = null)

class PhysicsValidationResult(issues: Collection<PhysicsIssue>) {
    val issues: List<PhysicsIssue> = frozenList(issues)
    val valid: Boolean get() = issues.isEmpty()
}
