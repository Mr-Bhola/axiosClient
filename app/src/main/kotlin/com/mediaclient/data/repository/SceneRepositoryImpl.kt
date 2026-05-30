package com.mediaclient.data.repository

import android.util.Log
import com.apollographql.apollo3.ApolloClient
import com.mediaclient.domain.model.AppError
import com.mediaclient.domain.model.Result
import com.mediaclient.domain.model.Scene
import com.mediaclient.domain.model.SceneFiles
import com.mediaclient.domain.model.ScenePaths
import com.mediaclient.domain.repository.SceneRepository
import com.mediaclient.graphql.GetAllScenesQuery
import com.mediaclient.util.UrlUtils
import javax.inject.Inject
import javax.inject.Provider
import javax.inject.Singleton
import com.mediaclient.data.local.SecureStorage

@Singleton
class SceneRepositoryImpl @Inject constructor(
    private val apolloClientProvider: Provider<ApolloClient>,
    private val secureStorage: SecureStorage
) : SceneRepository {

    override suspend fun getAllScenes(): Result<List<Scene>> {
        return try {
            Log.d("SceneRepository", "Fetching all scenes...")
            val endpoint = secureStorage.getEndpoint()
            val apolloClient = apolloClientProvider.get()
            val response = apolloClient.query(GetAllScenesQuery()).execute()
            
            Log.d("SceneRepository", "Response received. Has errors: ${response.hasErrors()}")
            Log.d("SceneRepository", "Response data: ${response.data}")
            Log.d("SceneRepository", "Response data allScenes: ${response.data?.allScenes}")
            Log.d("SceneRepository", "Response data allScenes size: ${response.data?.allScenes?.size}")
            
            if (response.hasErrors()) {
                val errorMsg = "GraphQL errors: ${response.errors?.joinToString()}"
                Log.e("SceneRepository", errorMsg)
                return Result.Error(
                    AppError.NetworkError(errorMsg)
                )
            }

            val allScenesData = response.data?.allScenes
            Log.d("SceneRepository", "allScenesData is null: ${allScenesData == null}")
            
            if (allScenesData == null) {
                Log.e("SceneRepository", "allScenes is null in response")
                return Result.Error(AppError.NetworkError("No data returned from server"))
            }

            val scenes = allScenesData.map { sceneData ->
                Log.d("SceneRepository", "Processing scene: id=${sceneData.id}, files=${sceneData.files}, paths=${sceneData.paths}")
                val fileData = sceneData.files?.firstOrNull()
                Scene(
                    id = sceneData.id,
                    files = SceneFiles(
                        duration = fileData?.duration?.toFloat(),
                        basename = fileData?.basename
                    ),
                    paths = ScenePaths(
                        stream = UrlUtils.normalizeUrl(sceneData.paths?.stream, endpoint),
                        screenshot = UrlUtils.normalizeUrl(sceneData.paths?.screenshot, endpoint),
                        preview = UrlUtils.normalizeUrl(sceneData.paths?.preview, endpoint)
                    )
                )
            }

            Log.d("SceneRepository", "Fetched ${scenes.size} scenes")
            Result.Success(scenes)
        } catch (e: Exception) {
            Log.e("SceneRepository", "Failed to fetch scenes", e)
            Result.Error(AppError.NetworkError("Failed to fetch scenes: ${e.message}", e))
        }
    }

    override suspend fun getSceneById(sceneId: String): Result<Scene> {
        return try {
            val result = getAllScenes()
            when (result) {
                is Result.Success -> {
                    val scene = result.data.find { it.id == sceneId }
                    if (scene != null) {
                        Result.Success(scene)
                    } else {
                        Result.Error(AppError.DataError("Scene not found"))
                    }
                }
                is Result.Error -> result
            }
        } catch (e: Exception) {
            Result.Error(AppError.NetworkError("Failed to fetch scene", e))
        }
    }

    override suspend fun refreshScenes() {
        // Clear cache if implemented
    }
}
