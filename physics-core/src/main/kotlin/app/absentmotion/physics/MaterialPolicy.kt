package app.absentmotion.physics

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt
import org.dyn4j.dynamics.Body
import org.dyn4j.dynamics.contact.Contact
import org.dyn4j.world.ContactCollisionData
import org.dyn4j.world.ValueMixer
import org.dyn4j.world.listener.ContactListenerAdapter

internal object MaterialPolicy {
    fun restitution(base: Double, weight: Double): Double = (base / sqrt(weight)).coerceIn(0.0, 1.0)
    fun retention(base: Double, weight: Double, dt: Double): Double = (1.0 - base / weight * 60.0 * dt).coerceIn(0.0, 1.0)
    fun staticRegime(speed: Double, previous: Boolean): Boolean = when {
        speed < 0.02 -> true
        speed > 0.04 -> false
        else -> previous
    }

    val mixer = object : ValueMixer {
        override fun mixFriction(first: Double, second: Double): Double = min(first, second)
        override fun mixRestitution(first: Double, second: Double): Double = max(first, second)
        override fun mixRestitutionVelocity(first: Double, second: Double): Double = 0.0
    }
}

internal data class PhysicsBodyTag(val id: Long)

internal class ContactMaterialPolicy(private val settings: WorldSettings) : ContactListenerAdapter<Body>() {
    private data class PairId(val first: Long, val second: Long)
    private val regimes = HashMap<PairId, Boolean>()
    private val seen = HashSet<PairId>()

    fun beforeStep() { seen.clear() }
    fun afterStep() { regimes.keys.retainAll(seen) }

    @Suppress("DEPRECATION")
    override fun preSolve(collision: ContactCollisionData<Body>, contact: Contact) {
        val constraint = collision.contactConstraint
        val first = constraint.body1
        val second = constraint.body2
        val id1 = (first.userData as PhysicsBodyTag).id
        val id2 = (second.userData as PhysicsBodyTag).id
        val pair = PairId(minOf(id1, id2), maxOf(id1, id2))
        seen.add(pair)
        val tangent = constraint.tangent
        var speed = 0.0
        for (point in constraint.contacts) {
            val a = first.getLinearVelocity(point.point)
            val b = second.getLinearVelocity(point.point)
            speed = max(speed, abs((a.x - b.x) * tangent.x + (a.y - b.y) * tangent.y))
        }
        val sticking = MaterialPolicy.staticRegime(speed, regimes[pair] ?: true)
        regimes[pair] = sticking
        constraint.friction = if (sticking) settings.staticFriction else settings.friction
    }
}
