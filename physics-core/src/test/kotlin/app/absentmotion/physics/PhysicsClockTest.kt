package app.absentmotion.physics

import org.junit.Assert.*
import org.junit.Test

class PhysicsClockTest {
    @Test fun nativeFrameCentersAreNotFrameStarts() {
        assertEquals(listOf(8, 25, 41, 58), PhysicsClock.sampleTimes(FrameRange(0, 3, 60)))
        assertEquals(listOf(16, 50, 83), PhysicsClock.sampleTimes(FrameRange(0, 2, 30)))
        assertEquals(listOf(220, 260, 300), PhysicsClock.sampleTimes(FrameRange(5, 7, 25)))
    }

    @Test fun supportedFrameGridsAreStrictlyIncreasing() {
        for (fps in 1..PhysicsLimits.MaxFps) {
            val times = PhysicsClock.sampleTimes(FrameRange(100, 700, fps))
            assertEquals(601, times.size)
            assertTrue(times.zipWithNext().all { (a, b) -> b > a })
            assertThrows(UnsupportedOperationException::class.java) { (times as MutableList<*>).clear() }
        }
    }

    @Test fun largeFrameIndicesDoNotWrapBeforeTheNativeTimeLimit() {
        assertEquals(2_000_000_002, PhysicsClock.frameCenterMs(480_000_000, 240))
        assertThrows(IllegalArgumentException::class.java) { PhysicsClock.frameCenterMs(Int.MAX_VALUE, 1) }
        assertThrows(IllegalArgumentException::class.java) { PhysicsClock.sampleTimes(FrameRange(Int.MAX_VALUE, Int.MAX_VALUE, 240)) }
    }

    @Test fun invalidInputsFailBeforeAllocatingAnUnboundedSampleList() {
        assertThrows(IllegalArgumentException::class.java) { PhysicsClock.sampleTimes(FrameRange(0, Int.MAX_VALUE, 60)) }
        assertThrows(IllegalArgumentException::class.java) { PhysicsClock.sampleTimes(FrameRange(-1, 0, 60)) }
        assertThrows(IllegalArgumentException::class.java) { PhysicsClock.sampleTimes(FrameRange(10, 9, 60)) }
        assertThrows(IllegalArgumentException::class.java) { PhysicsClock.sampleTimes(FrameRange(0, 1, 0)) }
        assertThrows(IllegalArgumentException::class.java) { PhysicsClock.frameCenterMs(0, 241) }
    }
}
