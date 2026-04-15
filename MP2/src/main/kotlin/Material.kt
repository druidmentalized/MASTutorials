package org.project

import java.time.LocalDateTime
import kotlin.time.Duration

data class Material(
    val url: String,
    val containsVideo: Boolean,
    val estimatedStudyTime: Duration,
    val module: Course.Module,
    val createdAt: LocalDateTime = LocalDateTime.now()
)
