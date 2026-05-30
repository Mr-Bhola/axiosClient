package com.mediaclient.domain.repository

import com.mediaclient.domain.model.Result
import com.mediaclient.domain.model.Scene

interface SceneRepository {
    suspend fun getAllScenes(): Result<List<Scene>>
    suspend fun getSceneById(sceneId: String): Result<Scene>
    suspend fun refreshScenes()
}
