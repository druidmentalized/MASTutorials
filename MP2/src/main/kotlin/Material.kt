package org.project

import java.time.LocalDateTime

data class Material(
    val url: String,
    val containsVideo: Boolean,
    val estimatedStudyTime: Double,
    val module: Course.Module,
    val createdAt: LocalDateTime = LocalDateTime.now()
)
