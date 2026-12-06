package app.absentmotion.physics

import org.junit.Assert.*
import org.junit.Test

class PhysicsTypesTest {
    private val body = BodyInput(1L, PhysicsVector(100.0, 200.0), CollisionProxy.Box(10.0, 20.0))
    private val frames = FrameRange(0, 2, 30)

    @Test fun inputCopiesTheBodyCollection() {
        val source = mutableListOf(body)
        val input = PhysicsInput(PhysicsVector(1920.0, 1080.0), frames, source)
        source.clear()
        assertEquals(listOf(body), input.bodies)
        assertThrows(UnsupportedOperationException::class.java) { (input.bodies as MutableList<*>).clear() }
    }

    @Test fun tracksAndResultsCopyTheirCollections() {
        val sample = PhysicsSample(0, 16, BodyPose(body.centerPx, 0.0))
        val source = mutableListOf(sample)
        val track = PoseTrack(body.layerId, source)
        source.clear()
        assertEquals(listOf(sample), track.samples)
        assertThrows(UnsupportedOperationException::class.java) { (track.samples as MutableList<*>).clear() }
        val tracks = mutableListOf(track)
        val result = PhysicsResult(frames, tracks)
        tracks.clear()
        assertEquals(listOf(track), result.tracks)
        assertThrows(UnsupportedOperationException::class.java) { (result.tracks as MutableList<*>).clear() }
        assertEquals(result, PhysicsResult(frames, listOf(PoseTrack(body.layerId, listOf(sample)))))
    }

    @Test fun validationResultsDoNotAliasCallerIssues() {
        val issues = mutableListOf(PhysicsIssue(PhysicsIssueCode.LayerId, "id"))
        val result = PhysicsValidationResult(issues)
        issues.clear()
        assertFalse(result.valid)
        assertEquals(1, result.issues.size)
        assertThrows(UnsupportedOperationException::class.java) { (result.issues as MutableList<*>).clear() }
    }

    @Test fun frameCountDoesNotOverflowInt() {
        assertEquals(4_294_967_296L, FrameRange(Int.MIN_VALUE, Int.MAX_VALUE, 30).sampleCount)
    }
}
