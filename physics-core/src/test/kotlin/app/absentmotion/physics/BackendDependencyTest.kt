package app.absentmotion.physics

import org.dyn4j.dynamics.Body
import org.dyn4j.geometry.Geometry
import org.dyn4j.geometry.MassType
import org.dyn4j.world.World
import org.junit.Assert.*
import org.junit.Test

class BackendDependencyTest {
    @Test fun pinnedBackendLinksAndResolvesBodyContactsWithoutPlatformLibraries() {
        val world = World<Body>()
        world.setGravity(0.0, 0.0)
        fun ball(x: Double, velocity: Double): Body = Body().also { b ->
            b.addFixture(Geometry.createCircle(0.5)).also { it.restitution = 1.0; it.restitutionVelocity = 0.0; it.friction = 0.0 }
            b.setMass(MassType.NORMAL)
            b.linearDamping = 0.0
            b.translate(x, 0.0)
            b.setLinearVelocity(velocity, 0.0)
            world.addBody(b)
        }
        val left = ball(-2.0, 2.0)
        val right = ball(2.0, -2.0)
        repeat(240) { world.step(1, 1.0 / 120.0) }
        assertTrue(left.linearVelocity.x < 0.0)
        assertTrue(right.linearVelocity.x > 0.0)
        assertTrue(left.worldCenter.x.isFinite() && right.worldCenter.x.isFinite())
    }
}
