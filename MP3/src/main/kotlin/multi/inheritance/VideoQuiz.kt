package org.project.multi.inheritance

import kotlin.random.Random
import kotlin.time.Duration

data class VideoQuiz(
    override val theme: String,
    override val videoLength: Duration,
    override val passThreshold: Double,
    val isInteractive: Boolean
) : Playable, Evaluable {
    override fun info() {
        super<Playable>.info()
        println("and")
        super<Evaluable>.info()
    }

    override fun play() {
        val interactivity = if (isInteractive) "interactive" else "non-interactive"
        println("Playing $interactivity video quiz...")
    }

    override fun evaluate(): Double = Random.nextDouble(0.0, 100.0)
}
