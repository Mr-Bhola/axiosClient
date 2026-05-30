package com.mediaclient.domain.model

data class MediaImage(
    val id: String,
    val paths: ImagePaths
)

data class ImagePaths(
    val image: String?,
    val preview: String?,
    val thumbnail: String?
)
