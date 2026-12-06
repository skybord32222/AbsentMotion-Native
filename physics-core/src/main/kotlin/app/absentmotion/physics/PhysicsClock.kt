package app.absentmotion.physics

internal data class PhysicsSubsteps(val count: Int, val seconds: Double)

object PhysicsClock {
    internal fun substeps(fps: Int, timeScale: Double): PhysicsSubsteps {
        require(fps in 1..PhysicsLimits.MaxFps && timeScale.isFinite() && timeScale in 0.0..3.0)
        if (timeScale == 0.0) return PhysicsSubsteps(0, 0.0)
        val frameSeconds = timeScale / fps
        val count = kotlin.math.ceil(frameSeconds * 60.0).toInt().coerceAtLeast(1)
        return PhysicsSubsteps(count, frameSeconds / count)
    }

    fun frameCenterMs(frame: Int, fps: Int): Int {
        require(frame >= 0 && fps in 1..PhysicsLimits.MaxFps)
        val millis = (2L * frame + 1L) * 500L / fps
        require(millis <= Int.MAX_VALUE)
        return millis.toInt()
    }

    fun sampleTimes(frames: FrameRange): List<Int> {
        require(frames.startFrame >= 0 && frames.endFrame >= frames.startFrame)
        require(frames.sampleCount in 1..PhysicsLimits.MaxSamples.toLong())
        frameCenterMs(frames.endFrame, frames.fps)
        return frozenList((0 until frames.sampleCount.toInt()).map { frameCenterMs(frames.startFrame + it, frames.fps) })
    }
}
