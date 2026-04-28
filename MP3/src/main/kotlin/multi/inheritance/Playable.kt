package org.project.multi.inheritance

import kotlin.time.Duration

interface Playable : Material {
    val videoLength: Duration
    fun play()
}
