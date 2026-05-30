package com.mediaclient.domain.model

data class Scene(
    val id: String,
    val files: SceneFiles,
    val paths: ScenePaths
)

data class SceneFiles(
    val duration: Float?,
    val basename: String?
)

data class ScenePaths(
    val stream: String?,
    val screenshot: String?,
    val preview: String?
)
