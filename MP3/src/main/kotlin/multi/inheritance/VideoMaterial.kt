package org.project.multi.inheritance

import kotlin.time.Duration

data class VideoMaterial(
    override val theme: String,
    override val videoLength: Duration
) : Playable {
    override fun play() {
        println("Playing some video of length $videoLength...")
    }
}
