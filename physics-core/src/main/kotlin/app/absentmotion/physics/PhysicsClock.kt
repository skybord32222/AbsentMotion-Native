package app.absentmotion.physics

object PhysicsClock {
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
