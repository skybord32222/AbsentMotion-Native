package app.absentmotion.physics

sealed interface PhysicsCalculation {
    data class Complete(val result: PhysicsResult) : PhysicsCalculation
    class InvalidInput(issues: Collection<PhysicsIssue>) : PhysicsCalculation {
        val issues: List<PhysicsIssue> = frozenList(issues)
    }
    data object Cancelled : PhysicsCalculation
    data class Failed(val reason: SimulationFailure, val layerId: Long? = null) : PhysicsCalculation
}

enum class SimulationFailure { BackendRejected, NonFiniteState, PositionLimit, InvalidAngle }
