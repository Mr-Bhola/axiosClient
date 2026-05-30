package com.mediaclient.data.repository

import com.apollographql.apollo3.ApolloClient
import com.mediaclient.domain.model.AppError
import com.mediaclient.domain.model.ImagePaths
import com.mediaclient.domain.model.MediaImage
import com.mediaclient.domain.model.Result
import com.mediaclient.domain.repository.ImageRepository
import com.mediaclient.graphql.GetAllImagesQuery
import com.mediaclient.data.local.SecureStorage
import com.mediaclient.util.UrlUtils
import javax.inject.Inject
import javax.inject.Provider
import javax.inject.Singleton

@Singleton
class ImageRepositoryImpl @Inject constructor(
    private val apolloClientProvider: Provider<ApolloClient>,
    private val secureStorage: SecureStorage
) : ImageRepository {

    override suspend fun getAllImages(): Result<List<MediaImage>> {
        return try {
            val endpoint = secureStorage.getEndpoint()
            val apolloClient = apolloClientProvider.get()
            val response = apolloClient.query(GetAllImagesQuery()).execute()
            
            if (response.hasErrors()) {
                return Result.Error(
                    AppError.NetworkError("GraphQL errors: ${response.errors?.joinToString()}")
                )
            }

            val images = response.data?.allImages?.mapNotNull { imageData ->
                MediaImage(
                    id = imageData.id,
                    paths = ImagePaths(
                        image = UrlUtils.normalizeUrl(imageData.paths?.image, endpoint),
                        preview = UrlUtils.normalizeUrl(imageData.paths?.preview, endpoint),
                        thumbnail = UrlUtils.normalizeUrl(imageData.paths?.thumbnail, endpoint)
                    )
                )
            } ?: emptyList()

            Result.Success(images)
        } catch (e: Exception) {
            Result.Error(AppError.NetworkError("Failed to fetch images", e))
        }
    }

    override suspend fun getImageById(imageId: String): Result<MediaImage> {
        return try {
            val result = getAllImages()
            when (result) {
                is Result.Success -> {
                    val image = result.data.find { it.id == imageId }
                    if (image != null) {
                        Result.Success(image)
                    } else {
                        Result.Error(AppError.DataError("Image not found"))
                    }
                }
                is Result.Error -> result
            }
        } catch (e: Exception) {
            Result.Error(AppError.NetworkError("Failed to fetch image", e))
        }
    }

    override suspend fun refreshImages() {
        // Clear cache if implemented
    }
}
