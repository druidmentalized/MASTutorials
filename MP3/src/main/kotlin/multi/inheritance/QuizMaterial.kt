package org.project.multi.inheritance

import kotlin.random.Random

data class QuizMaterial(
    override val theme: String,
    override val passThreshold: Double
) : Evaluable {
    override fun evaluate(): Double = Random.nextDouble(50.0, 100.0) - Random.nextDouble(0.0, 50.0)
}
