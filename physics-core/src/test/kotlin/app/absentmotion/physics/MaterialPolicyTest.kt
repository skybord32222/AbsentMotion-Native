package app.absentmotion.physics

import org.junit.Assert.*
import org.junit.Test

class MaterialPolicyTest {
    @Test fun bounceUsesWeightAndRemainsWithinPhysicalLimits() {
        assertEquals(0.6, MaterialPolicy.restitution(0.6, 1.0), 0.0)
        assertEquals(0.3, MaterialPolicy.restitution(0.6, 4.0), 1e-12)
        assertEquals(1.0, MaterialPolicy.restitution(0.6, 0.01), 0.0)
    }

    @Test fun dampingUsesElapsedSubstepAndWeightWithoutDoubleApplication() {
        assertEquals(0.99, MaterialPolicy.retention(0.01, 1.0, 1.0 / 60), 1e-12)
        assertEquals(0.995, MaterialPolicy.retention(0.01, 1.0, 1.0 / 120), 1e-12)
        assertEquals(0.9975, MaterialPolicy.retention(0.01, 4.0, 1.0 / 60), 1e-12)
        assertEquals(0.0, MaterialPolicy.retention(0.1, 0.01, 1.0 / 60), 0.0)
        assertEquals(1.0, MaterialPolicy.retention(0.0, 1.0, 1.0 / 60), 0.0)
    }

    @Test fun hysteresisDoesNotChatterInTheTransitionBand() {
        assertTrue(MaterialPolicy.staticRegime(0.01, false))
        assertFalse(MaterialPolicy.staticRegime(0.05, true))
        assertTrue(MaterialPolicy.staticRegime(0.03, true))
        assertFalse(MaterialPolicy.staticRegime(0.03, false))
        assertTrue(MaterialPolicy.staticRegime(0.02, true))
        assertFalse(MaterialPolicy.staticRegime(0.04, false))
    }

    @Test fun pairMixingUsesMinimumFrictionAndMaximumBounceWithoutACutoff() {
        assertEquals(0.2, MaterialPolicy.mixer.mixFriction(0.2, 0.7), 0.0)
        assertEquals(0.7, MaterialPolicy.mixer.mixRestitution(0.2, 0.7), 0.0)
        assertEquals(0.0, MaterialPolicy.mixer.mixRestitutionVelocity(0.2, 0.7), 0.0)
    }

    @Test fun frameSteppingNeverExceedsOneSixtiethAndPreservesFrameDuration() {
        for (fps in 1..PhysicsLimits.MaxFps) for (scale in listOf(0.0, 0.25, 1.0, 2.0, 3.0)) {
            val plan = PhysicsClock.substeps(fps, scale)
            assertEquals(scale / fps, plan.count * plan.seconds, 1e-12)
            assertTrue(plan.seconds <= 1.0 / 60.0 + 1e-14)
            assertTrue(plan.count in 0..180)
            assertEquals(scale == 0.0, plan.count == 0)
        }
    }

    @Test fun invalidSteppingParametersAreRejected() {
        assertThrows(IllegalArgumentException::class.java) { PhysicsClock.substeps(0, 1.0) }
        assertThrows(IllegalArgumentException::class.java) { PhysicsClock.substeps(60, Double.NaN) }
        assertThrows(IllegalArgumentException::class.java) { PhysicsClock.substeps(60, -1.0) }
    }
}
