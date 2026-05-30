package com.mediaclient.domain.repository

import com.mediaclient.domain.model.MediaImage
import com.mediaclient.domain.model.Result

interface ImageRepository {
    suspend fun getAllImages(): Result<List<MediaImage>>
    suspend fun getImageById(imageId: String): Result<MediaImage>
    suspend fun refreshImages()
}
