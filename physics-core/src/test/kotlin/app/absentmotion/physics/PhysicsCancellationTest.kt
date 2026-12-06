package app.absentmotion.physics

import java.util.concurrent.CancellationException
import org.junit.Assert.*
import org.junit.Test

class PhysicsCancellationTest {
    private fun input(scale: Double = 1.0) = PhysicsInput(
        PhysicsVector(400.0, 400.0), FrameRange(0, 120, 60),
        listOf(BodyInput(1, PhysicsVector(100.0, 100.0), CollisionProxy.Circle(10.0))),
        WorldSettings(timeScale = scale),
    )

    @Test fun cancellationBeforeWorkReturnsNoResult() {
        assertEquals(PhysicsCalculation.Cancelled, PhysicsSimulation.calculate(input()) { true })
    }

    @Test fun cancellationDuringSteppingDiscardsAllPartialTracksAndDoesNotPoisonReplay() {
        var calls = 0
        assertEquals(PhysicsCalculation.Cancelled, PhysicsSimulation.calculate(input()) { ++calls > 10 })
        assertEquals(PhysicsSimulation.calculate(input()), PhysicsSimulation.calculate(input()))
    }

    @Test fun cancellationIsCheckedBetweenSubstepsWithinOneLongOutputFrame() {
        val request = PhysicsInput(PhysicsVector(400.0, 400.0), FrameRange(0, 1, 1), input().bodies, WorldSettings(timeScale = 3.0))
        var checks = 0
        assertEquals(PhysicsCalculation.Cancelled, PhysicsSimulation.calculate(request) { ++checks > 5 })
        assertEquals(6, checks)
    }

    @Test fun cancellationIsCheckedBeforePublishingACompleteResult() {
        var checks = 0
        assertTrue(PhysicsSimulation.calculate(input()) { checks++; false } is PhysicsCalculation.Complete)
        var next = 0
        assertEquals(PhysicsCalculation.Cancelled, PhysicsSimulation.calculate(input()) { ++next == checks })
    }

    @Test fun pausedSimulationAlsoHonorsCancellationDuringTrackGeneration() {
        var calls = 0
        assertEquals(PhysicsCalculation.Cancelled, PhysicsSimulation.calculate(input(0.0)) { ++calls > 10 })
    }

    @Test fun threadInterruptIsHonoredAndNotClearedByTheCalculator() {
        Thread.currentThread().interrupt()
        try {
            assertEquals(PhysicsCalculation.Cancelled, PhysicsSimulation.calculate(input()))
            assertTrue(Thread.currentThread().isInterrupted)
        } finally {
            Thread.interrupted()
        }
    }

    @Test fun callerCancellationExceptionsAreNotConvertedIntoSuccessfulOrFailedPhysics() {
        assertThrows(CancellationException::class.java) { PhysicsSimulation.calculate(input()) { throw CancellationException() } }
        var calls = 0
        assertThrows(CancellationException::class.java) { PhysicsSimulation.calculate(input()) { if (++calls == 2) throw CancellationException(); false } }
    }

    @Test fun predicateErrorsDuringBodyCreationAreNotMisreportedAsBackendFailures() {
        var calls = 0
        assertThrows(IllegalArgumentException::class.java) { PhysicsSimulation.calculate(input()) { if (++calls == 2) throw IllegalArgumentException("caller"); false } }
    }
}
