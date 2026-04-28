package org.project.multi.inheritance

import kotlin.time.Duration

interface Playable : Material {
    override fun info() {
        println("This can be played.")
    }

    val videoLength: Duration
    fun play()
}
