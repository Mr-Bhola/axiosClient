# Design Document: Android Media Client

## Overview

The Android Media Client is a native Kotlin application built with Jetpack Compose that provides a modern, performant interface for browsing and consuming media content from a GraphQL server. The application follows MVVM architecture with clean separation of concerns, utilizing industry-standard libraries for networking (Apollo GraphQL, OkHttp), image loading (Coil), and video playback (Media3/ExoPlayer).

The design prioritizes:
- **Security**: Encrypted credential storage using EncryptedSharedPreferences
- **Performance**: Efficient pagination, lazy loading, and caching for large datasets (100k+ items)
- **User Experience**: Material 3 design with smooth animations and responsive layouts
- **Flexibility**: Support for both LAN and Cloudflare Tunnel endpoints with automatic detection
- **Maintainability**: Modular architecture with clear separation between data, domain, and presentation layers

## Architecture

### High-Level Architecture

The application follows a layered MVVM architecture:

```
┌─────────────────────────────────────────────────────────┐
│                    Presentation Layer                    │
│  (Jetpack Compose UI + ViewModels + StateFlow)          │
└─────────────────────────────────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────┐
│                     Domain Layer                         │
│        (Use Cases + Domain Models + Repositories)        │
└─────────────────────────────────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────┐
│                      Data Layer                          │
│  (GraphQL Client + Local Storage + Network + Cache)     │
└─────────────────────────────────────────────────────────┘
```

### Module Structure

```
app/
├── src/main/kotlin/com/mediaclient/
│   ├── data/
│   │   ├── remote/          # GraphQL API, Apollo client
│   │   ├── local/           # EncryptedSharedPreferences, cache
│   │   ├── repository/      # Repository implementations
│   │   └── model/           # Data transfer objects
│   ├── domain/
│   │   ├── model/           # Domain entities
│   │   ├── repository/      # Repository interfaces
│   │   └── usecase/         # Business logic use cases
│   ├── presentation/
│   │   ├── splash/          # Splash screen
│   │   ├── login/           # Login screen
│   │   ├── home/            # Home screen with scene grid
│   │   ├── detail/          # Scene detail screen
│   │   ├── viewer/          # Media viewer (fullscreen)
│   │   ├── settings/        # Settings screen
│   │   ├── common/          # Shared UI components
│   │   └── theme/           # Material 3 theme
│   ├── di/                  # Dependency injection (Hilt)
│   └── util/                # Utilities and extensions
```

### Technology Stack

- **UI Framework**: Jetpack Compose with Material 3
- **Architecture**: MVVM with StateFlow
- **Dependency Injection**: Hilt
- **Networking**: Apollo GraphQL 3.x, OkHttp 4.x
- **Image Loading**: Coil 2.x
- **Video Playback**: Media3 ExoPlayer
- **Secure Storage**: EncryptedSharedPreferences (Jetpack Security)
- **Navigation**: Compose Navigation
- **Coroutines**: Kotlin Coroutines with Flow
- **Build System**: Gradle with Kotlin DSL

## Components and Interfaces

### 1. Authentication System

#### AuthenticationManager

Handles user authentication and token management.

```kotlin
interface AuthenticationManager {
    suspend fun authenticateWithApiKey(apiKey: String): Result<AuthToken>
    suspend fun authenticateWithCredentials(username: String, password: String): Result<AuthToken>
    suspend fun getCurrentToken(): AuthToken?
    suspend fun isAuthenticated(): Boolean
    suspend fun logout()
}

data class AuthToken(
    val token: String,
    val expiresAt: Long?
)

sealed class AuthResult {
    data class Success(val token: AuthToken) : AuthResult()
    data class Error(val message: String, val code: AuthErrorCode) : AuthResult()
}

enum class AuthErrorCode {
    INVALID_CREDENTIALS,
    NETWORK_ERROR,
    SERVER_ERROR,
    UNKNOWN
}
```

#### EncryptedStorage

Provides secure storage for sensitive data.

```kotlin
interface SecureStorage {
    suspend fun saveAuthToken(token: String)
    suspend fun getAuthToken(): String?
    suspend fun saveEndpoint(endpoint: String)
    suspend fun getEndpoint(): String?
    suspend fun clear()
}

class EncryptedStorageImpl(context: Context) : SecureStorage {
    private val sharedPreferences = EncryptedSharedPreferences.create(
        context,
        "secure_prefs",
        MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )
    
    // Implementation details...
}
```

### 2. Endpoint Management

#### EndpointManager

Manages server endpoint configuration and selection.

```kotlin
interface EndpointManager {
    suspend fun setLanEndpoint(url: String): Result<Unit>
    suspend fun setCloudflareEndpoint(url: String): Result<Unit>
    suspend fun getCurrentEndpoint(): String
    suspend fun isLanAvailable(): Boolean
    suspend fun setAutoDetectLan(enabled: Boolean)
}

data class EndpointConfig(
    val lanEndpoint: String = "http://192.168.100.50:9999/graphql",
    val cloudflareEndpoint: String? = null,
    val autoDetectLan: Boolean = true,
    val currentEndpoint: EndpointType = EndpointType.LAN
)

enum class EndpointType {
    LAN,
    CLOUDFLARE
}
```

### 3. GraphQL Client

#### Apollo Client Configuration

```kotlin
class ApolloClientProvider(
    private val endpointManager: EndpointManager,
    private val secureStorage: SecureStorage,
    private val okHttpClient: OkHttpClient
) {
    fun provideApolloClient(): ApolloClient {
        return ApolloClient.Builder()
            .serverUrl(endpointManager.getCurrentEndpoint())
            .okHttpClient(okHttpClient)
            .addHttpInterceptor(AuthInterceptor(secureStorage))
            .build()
    }
}

class AuthInterceptor(
    private val secureStorage: SecureStorage
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { secureStorage.getAuthToken() }
        val request = chain.request().newBuilder()
            .addHeader("ApiKey", token ?: "")
            .build()
        return chain.proceed(request)
    }
}
```

#### GraphQL Queries

```graphql
# Fetch all scenes (videos)
query GetAllScenes {
  allScenes {
    id
    files {
      duration
      basename
    }
    paths {
      stream
      screenshot
      preview
    }
  }
}

# Fetch all images
query GetAllImages {
  allImages {
    id
    paths {
      image
      preview
      thumbnail
    }
  }
}

# Note: Authentication is handled via ApiKey header, not a GraphQL mutation
# The server validates the ApiKey header on each request
```

### 4. Repository Layer

#### SceneRepository

Provides access to scene data with caching.

```kotlin
interface SceneRepository {
    suspend fun getAllScenes(): Result<List<Scene>>
    suspend fun getSceneById(sceneId: String): Result<Scene>
    suspend fun refreshScenes()
}

interface ImageRepository {
    suspend fun getAllImages(): Result<List<MediaImage>>
    suspend fun getImageById(imageId: String): Result<MediaImage>
    suspend fun refreshImages()
}

class SceneRepositoryImpl(
    private val apolloClient: ApolloClient,
    private val cacheManager: CacheManager
) : SceneRepository {
    
    override suspend fun getAllScenes(): Result<List<Scene>> {
        return try {
            val response = apolloClient.query(GetAllScenesQuery()).execute()
            val scenes = response.data?.allScenes?.map { it.toScene() } ?: emptyList()
            Result.Success(scenes)
        } catch (e: Exception) {
            Result.Error(AppError.NetworkError("Failed to fetch scenes", e))
        }
    }
    
    // Implementation details...
}
```

#### ImageRepositoryImpl

Implements image data fetching.

```kotlin
class ImageRepositoryImpl(
    private val apolloClient: ApolloClient,
    private val cacheManager: CacheManager
) : ImageRepository {
    
    override suspend fun getAllImages(): Result<List<MediaImage>> {
        return try {
            val response = apolloClient.query(GetAllImagesQuery()).execute()
            val images = response.data?.allImages?.map { it.toMediaImage() } ?: emptyList()
            Result.Success(images)
        } catch (e: Exception) {
            Result.Error(AppError.NetworkError("Failed to fetch images", e))
        }
    }
    
    override suspend fun getImageById(imageId: String): Result<MediaImage> {
        return try {
            val response = apolloClient.query(GetAllImagesQuery()).execute()
            val image = response.data?.allImages?.find { it.id == imageId }?.toMediaImage()
            if (image != null) {
                Result.Success(image)
            } else {
                Result.Error(AppError.DataError("Image not found"))
            }
        } catch (e: Exception) {
            Result.Error(AppError.NetworkError("Failed to fetch image", e))
        }
    }
    
    override suspend fun refreshImages() {
        // Clear cache and refetch
        cacheManager.clearImageCache()
    }
}
```

### 5. State Management

#### UI State Sealed Classes

```kotlin
sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String, val throwable: Throwable? = null) : UiState<Nothing>()
}
```

#### ViewModels

```kotlin
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val sceneRepository: SceneRepository,
    private val imageRepository: ImageRepository
) : ViewModel() {
    
    private val _scenesState = MutableStateFlow<UiState<List<Scene>>>(UiState.Loading)
    val scenesState: StateFlow<UiState<List<Scene>>> = _scenesState.asStateFlow()
    
    private val _imagesState = MutableStateFlow<UiState<List<MediaImage>>>(UiState.Loading)
    val imagesState: StateFlow<UiState<List<MediaImage>>> = _imagesState.asStateFlow()
    
    init {
        loadScenes()
        loadImages()
    }
    
    private fun loadScenes() {
        viewModelScope.launch {
            _scenesState.value = UiState.Loading
            when (val result = sceneRepository.getAllScenes()) {
                is Result.Success -> _scenesState.value = UiState.Success(result.data)
                is Result.Error -> _scenesState.value = UiState.Error(result.error.toUserMessage())
            }
        }
    }
    
    private fun loadImages() {
        viewModelScope.launch {
            _imagesState.value = UiState.Loading
            when (val result = imageRepository.getAllImages()) {
                is Result.Success -> _imagesState.value = UiState.Success(result.data)
                is Result.Error -> _imagesState.value = UiState.Error(result.error.toUserMessage())
            }
        }
    }
    
    fun refresh() {
        loadScenes()
        loadImages()
    }
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authenticationManager: AuthenticationManager,
    private val endpointManager: EndpointManager
) : ViewModel() {
    
    private val _state = MutableStateFlow<LoginState>(LoginState.Idle)
    val state: StateFlow<LoginState> = _state.asStateFlow()
    
    fun authenticateWithApiKey(apiKey: String) {
        viewModelScope.launch {
            _state.value = LoginState.Loading
            when (val result = authenticationManager.authenticateWithApiKey(apiKey)) {
                is Result.Success -> _state.value = LoginState.Success
                is Result.Error -> _state.value = LoginState.Error(result.message)
            }
        }
    }
    
    fun authenticateWithCredentials(username: String, password: String) {
        viewModelScope.launch {
            _state.value = LoginState.Loading
            when (val result = authenticationManager.authenticateWithCredentials(username, password)) {
                is Result.Success -> _state.value = LoginState.Success
                is Result.Error -> _state.value = LoginState.Error(result.message)
            }
        }
    }
}

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    object Success : LoginState()
    data class Error(val message: String) : LoginState()
}
```

### 6. Image Loading

#### Coil Configuration

```kotlin
class ImageLoaderProvider(private val context: Context) {
    
    fun provideImageLoader(): ImageLoader {
        return ImageLoader.Builder(context)
            .memoryCache {
                MemoryCache.Builder(context)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(context.cacheDir.resolve("image_cache"))
                    .maxSizeBytes(512 * 1024 * 1024) // 512 MB
                    .build()
            }
            .respectCacheHeaders(false)
            .build()
    }
}
```

### 7. Video Playback

#### ExoPlayer Configuration

```kotlin
class VideoPlayerManager(private val context: Context) {
    
    fun createPlayer(): ExoPlayer {
        return ExoPlayer.Builder(context)
            .setLoadControl(
                DefaultLoadControl.Builder()
                    .setBufferDurationsMs(
                        DefaultLoadControl.DEFAULT_MIN_BUFFER_MS,
                        DefaultLoadControl.DEFAULT_MAX_BUFFER_MS,
                        DefaultLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_MS,
                        DefaultLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS
                    )
                    .build()
            )
            .build()
    }
    
    fun playVideo(player: ExoPlayer, url: String) {
        val mediaItem = MediaItem.fromUri(url)
        player.setMediaItem(mediaItem)
        player.prepare()
        player.play()
    }
}

@Composable
fun VideoPlayer(
    videoUrl: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(videoUrl))
            prepare()
        }
    }
    
    DisposableEffect(
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                }
            },
            modifier = modifier
        )
    ) {
        onDispose {
            exoPlayer.release()
        }
    }
}
```

### 8. Navigation

#### Navigation Graph

```kotlin
sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Home : Screen("home")
    object SceneDetail : Screen("scene/{sceneId}") {
        fun createRoute(sceneId: String) = "scene/$sceneId"
    }
    object MediaViewer : Screen("viewer/{mediaUrl}") {
        fun createRoute(mediaUrl: String) = "viewer/${Uri.encode(mediaUrl)}"
    }
    object Settings : Screen("settings")
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    
    NavHost(navController = navController, startDestination = Screen.Splash.route) {
        composable(Screen.Splash.route) {
            SplashScreen(navController)
        }
        composable(Screen.Login.route) {
            LoginScreen(navController)
        }
        composable(Screen.Home.route) {
            HomeScreen(navController)
        }
        composable(
            route = Screen.SceneDetail.route,
            arguments = listOf(navArgument("sceneId") { type = NavType.StringType })
        ) { backStackEntry ->
            val sceneId = backStackEntry.arguments?.getString("sceneId")
            SceneDetailScreen(navController, sceneId!!)
        }
        composable(
            route = Screen.MediaViewer.route,
            arguments = listOf(navArgument("mediaUrl") { type = NavType.StringType })
        ) { backStackEntry ->
            val mediaUrl = backStackEntry.arguments?.getString("mediaUrl")
            MediaViewerScreen(navController, Uri.decode(mediaUrl!!))
        }
        composable(Screen.Settings.route) {
            SettingsScreen(navController)
        }
    }
}
```

## Data Models

### Domain Models

```kotlin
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

data class MediaImage(
    val id: String,
    val paths: ImagePaths
)

data class ImagePaths(
    val image: String?,
    val preview: String?,
    val thumbnail: String?
)

data class User(
    val id: String,
    val username: String,
    val token: String
)
```

### GraphQL Response Models

```kotlin
// Generated by Apollo GraphQL codegen
data class GetAllScenesQuery.AllScene(
    val id: String,
    val files: Files?,
    val paths: Paths?
)

data class GetAllImagesQuery.AllImage(
    val id: String,
    val paths: ImagePaths?
)

// Mapper extensions
fun GetAllScenesQuery.AllScene.toScene(): Scene {
    return Scene(
        id = id,
        files = SceneFiles(
            duration = files?.duration,
            basename = files?.basename
        ),
        paths = ScenePaths(
            stream = paths?.stream,
            screenshot = paths?.screenshot,
            preview = paths?.preview
        )
    )
}

fun GetAllImagesQuery.AllImage.toMediaImage(): MediaImage {
    return MediaImage(
        id = id,
        paths = ImagePaths(
            image = paths?.image,
            preview = paths?.preview,
            thumbnail = paths?.thumbnail
        )
    )
}
```

## Data Models

### Presentation Models (UI-specific)

```kotlin
data class SceneUiModel(
    val scene: Scene,
    val isLoading: Boolean = false,
    val error: String? = null
)

data class LoginFormState(
    val endpoint: String = "",
    val authMethod: AuthMethod = AuthMethod.API_KEY,
    val apiKey: String = "",
    val username: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

enum class AuthMethod {
    API_KEY,
    CREDENTIALS
}
```



## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: Authentication Persistence

*For any* successful authentication (via API key or credentials), the resulting authentication token should be persisted to encrypted storage and retrievable on subsequent application starts.

**Validates: Requirements 1.1, 1.2, 1.3**

### Property 2: Authentication Failure Feedback

*For any* invalid authentication attempt (invalid API key or incorrect credentials), the Authentication_Manager should return a descriptive error message indicating the failure reason.

**Validates: Requirements 1.4, 12.2**

### Property 3: Endpoint URL Validation

*For any* endpoint URL (LAN or Cloudflare), the Endpoint_Manager should validate the URL format before storing it, rejecting malformed URLs with appropriate error messages.

**Validates: Requirements 2.1, 2.2**

### Property 4: Endpoint Switching Consistency

*For any* sequence of endpoint switches between LAN and Cloudflare, the currently active endpoint should always match the most recently selected endpoint, and all subsequent API requests should use that endpoint.

**Validates: Requirements 2.3, 2.4**

### Property 5: Automatic LAN Preference

*For any* network state where LAN detection is enabled and the LAN endpoint is reachable, the Endpoint_Manager should automatically select the LAN endpoint over the Cloudflare endpoint.

**Validates: Requirements 2.5**

### Property 6: GraphQL Request Format

*For any* GraphQL request, the Media_Client should send a POST request with the ApiKey header set and the request body containing both the GraphQL query and variables in valid JSON format.

**Validates: Requirements 3.1, 3.2**

### Property 7: Network Retry with Exponential Backoff

*For any* failed network request (GraphQL or otherwise), the Media_Client should implement retry logic with exponentially increasing delays between attempts, up to a maximum number of retries.

**Validates: Requirements 3.3, 12.5**

### Property 8: Cursor-Based Pagination

*For any* scene list fetch operation, the Pagination_Manager should use cursor-based pagination (not offset-based), passing the cursor from the previous page's response to fetch the next page.

**Validates: Requirements 4.1**

### Property 9: Automatic Page Prefetch

*For any* scene list where the user scrolls within a threshold distance of the end, the Pagination_Manager should automatically trigger fetching of the next page before the user reaches the actual end.

**Validates: Requirements 4.2, 15.3**

### Property 10: Scene Thumbnail Display

*For any* scene displayed in the UI, the scene should have an associated thumbnail image that is loaded and displayed.

**Validates: Requirements 4.4**

### Property 11: Picture-in-Picture Support

*For any* video being played, the Media_Player should support entering Picture-in-Picture mode, allowing the video to continue playing in a floating window when the user navigates away.

**Validates: Requirements 5.3**

### Property 12: Scene Selection Navigation

*For any* scene selected by the user, the Media_Client should navigate to the Scene Detail Screen with the correct scene ID passed as a navigation parameter.

**Validates: Requirements 6.4**

### Property 13: Media Viewer Navigation

*For any* media item (image or video) selected for fullscreen viewing, the Media_Client should navigate to the Media Viewer screen with the correct media URL passed as a navigation parameter.

**Validates: Requirements 6.5**

### Property 14: State Change Observability

*For any* state change in a ViewModel, the new state should be emitted to all StateFlow observers, allowing the UI to react to the change.

**Validates: Requirements 7.4**

### Property 15: Responsive Grid Layout

*For any* screen size (phone or tablet dimensions), the scene grid layout should adapt by adjusting the number of columns to maintain optimal item sizing and spacing.

**Validates: Requirements 8.4**

### Property 16: Settings Modification Persistence

*For any* setting modified in the Settings screen (endpoint configuration or authentication method), the change should be persisted and reflected immediately in the application behavior.

**Validates: Requirements 9.1, 9.2**

### Property 17: Logout Token Clearing

*For any* logout request, the Authentication_Manager should clear all stored authentication tokens from encrypted storage, requiring re-authentication on next app launch.

**Validates: Requirements 9.3**

### Property 18: Cache Clearing Completeness

*For any* cache clearing request, the Media_Client should remove all cached thumbnails and data, resulting in fresh network requests for subsequently viewed content.

**Validates: Requirements 9.4, 11.3**

### Property 19: Encrypted Storage Round-Trip

*For any* sensitive data (API keys, authentication tokens) stored in Encrypted_Storage, storing then retrieving the data should produce a value equal to the original, and the persisted data should not be readable as plaintext.

**Validates: Requirements 10.2, 10.3, 10.4**

### Property 20: Encryption Error Handling

*For any* encryption or decryption failure in Encrypted_Storage, the system should return an appropriate error result rather than crashing or returning corrupted data.

**Validates: Requirements 10.5**

### Property 21: Cache-First Image Loading

*For any* thumbnail image that exists in the cache, the Image_Loader should load from cache without making a network request, only falling back to network if the cache entry is missing or invalid.

**Validates: Requirements 11.2, 15.2**

### Property 22: Offline Cached Image Display

*For any* thumbnail image that has been cached, the Media_Client should be able to display it even when the network is unavailable.

**Validates: Requirements 11.4**

### Property 23: Network Error User Feedback

*For any* network request failure, the Media_Client should display a user-friendly error message and provide retry options where applicable.

**Validates: Requirements 12.1, 12.3**

### Property 24: GraphQL Response Validation

*For any* GraphQL response received, the Media_Client should validate the response structure against the expected schema, rejecting malformed responses with appropriate errors.

**Validates: Requirements 14.5**

### Property 25: Lazy Rendering of Grid Items

*For any* scene grid being rendered, only the scenes currently visible on screen (plus a small buffer) should be rendered, with off-screen items being recycled or not rendered at all.

**Validates: Requirements 15.1**

### Property 26: Navigation Transition Performance

*For any* navigation between screens, the transition should complete within 300ms, ensuring responsive user experience.

**Validates: Requirements 15.5**

## Error Handling

### Error Categories

The application handles errors in the following categories:

1. **Network Errors**
   - Connection timeout
   - No internet connection
   - Server unreachable
   - DNS resolution failure

2. **Authentication Errors**
   - Invalid API key
   - Invalid credentials
   - Expired token
   - Insufficient permissions

3. **Data Errors**
   - Malformed GraphQL response
   - Schema validation failure
   - Missing required fields
   - Invalid data types

4. **Storage Errors**
   - Encryption/decryption failure
   - Disk space exhausted
   - Permission denied

5. **Playback Errors**
   - Unsupported media format
   - Corrupted media file
   - Insufficient buffer

### Error Handling Strategy

```kotlin
sealed class AppError {
    data class NetworkError(val message: String, val cause: Throwable?) : AppError()
    data class AuthenticationError(val code: AuthErrorCode, val message: String) : AppError()
    data class DataError(val message: String) : AppError()
    data class StorageError(val message: String) : AppError()
    data class PlaybackError(val message: String) : AppError()
}

// Result wrapper for operations that can fail
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val error: AppError) : Result<Nothing>()
}

// Extension functions for error handling
fun <T> Result<T>.onSuccess(action: (T) -> Unit): Result<T> {
    if (this is Result.Success) action(data)
    return this
}

fun <T> Result<T>.onError(action: (AppError) -> Unit): Result<T> {
    if (this is Result.Error) action(error)
    return this
}
```

### Retry Logic

```kotlin
class RetryPolicy(
    val maxAttempts: Int = 3,
    val initialDelayMs: Long = 1000,
    val maxDelayMs: Long = 10000,
    val multiplier: Double = 2.0
) {
    suspend fun <T> execute(block: suspend () -> T): Result<T> {
        var currentDelay = initialDelayMs
        repeat(maxAttempts) { attempt ->
            try {
                return Result.Success(block())
            } catch (e: Exception) {
                if (attempt == maxAttempts - 1) {
                    return Result.Error(AppError.NetworkError("Max retries exceeded", e))
                }
                delay(currentDelay)
                currentDelay = (currentDelay * multiplier).toLong().coerceAtMost(maxDelayMs)
            }
        }
        return Result.Error(AppError.NetworkError("Unexpected retry failure", null))
    }
}
```

### User-Facing Error Messages

```kotlin
fun AppError.toUserMessage(): String {
    return when (this) {
        is AppError.NetworkError -> "Unable to connect to server. Please check your internet connection."
        is AppError.AuthenticationError -> when (code) {
            AuthErrorCode.INVALID_CREDENTIALS -> "Invalid username or password. Please try again."
            AuthErrorCode.NETWORK_ERROR -> "Unable to authenticate. Please check your connection."
            AuthErrorCode.SERVER_ERROR -> "Server error during authentication. Please try again later."
            AuthErrorCode.UNKNOWN -> "Authentication failed. Please try again."
        }
        is AppError.DataError -> "Unable to load data. Please try again."
        is AppError.StorageError -> "Storage error occurred. Please check device storage."
        is AppError.PlaybackError -> "Unable to play media. The file may be corrupted or unsupported."
    }
}
```

## Testing Strategy

### Dual Testing Approach

The application uses a comprehensive testing strategy combining both unit tests and property-based tests:

- **Unit Tests**: Verify specific examples, edge cases, and error conditions
- **Property-Based Tests**: Verify universal properties across all inputs

Together, these approaches provide comprehensive coverage where unit tests catch concrete bugs and property-based tests verify general correctness.

### Property-Based Testing Configuration

**Library**: Kotest Property Testing (for Kotlin)

**Configuration**:
- Minimum 100 iterations per property test
- Each property test references its design document property
- Tag format: `Feature: android-media-client, Property {number}: {property_text}`

**Example Property Test**:

```kotlin
class AuthenticationPropertyTests : StringSpec({
    
    "Property 1: Authentication Persistence" {
        // Feature: android-media-client, Property 1: Authentication Persistence
        checkAll(100, Arb.string(10..50)) { apiKey ->
            val authManager = AuthenticationManager()
            val storage = MockSecureStorage()
            
            // Authenticate with API key
            val result = authManager.authenticateWithApiKey(apiKey)
            
            // Verify token is stored
            result.onSuccess { token ->
                val storedToken = storage.getAuthToken()
                storedToken shouldBe token.token
            }
        }
    }
    
    "Property 19: Encrypted Storage Round-Trip" {
        // Feature: android-media-client, Property 19: Encrypted Storage Round-Trip
        checkAll(100, Arb.string(10..100)) { sensitiveData ->
            val storage = EncryptedStorageImpl(context)
            
            // Store data
            storage.saveAuthToken(sensitiveData)
            
            // Retrieve data
            val retrieved = storage.getAuthToken()
            
            // Verify round-trip
            retrieved shouldBe sensitiveData
            
            // Verify not stored as plaintext
            val rawPrefs = context.getSharedPreferences("secure_prefs", Context.MODE_PRIVATE)
            val rawValue = rawPrefs.getString("auth_token", null)
            rawValue shouldNotBe sensitiveData
        }
    }
})
```

### Unit Testing Strategy

**Framework**: JUnit 5 with MockK for mocking

**Test Categories**:

1. **ViewModel Tests**: Test state management and business logic
2. **Repository Tests**: Test data fetching and caching
3. **Use Case Tests**: Test domain logic
4. **UI Tests**: Test Composable functions with Compose Testing
5. **Integration Tests**: Test component interactions

**Example Unit Tests**:

```kotlin
class LoginViewModelTest {
    
    private lateinit var viewModel: LoginViewModel
    private lateinit var authManager: AuthenticationManager
    
    @BeforeEach
    fun setup() {
        authManager = mockk()
        viewModel = LoginViewModel(authManager, mockk())
    }
    
    @Test
    fun `login with valid API key updates state to success`() = runTest {
        // Given
        val apiKey = "valid-api-key"
        coEvery { authManager.authenticateWithApiKey(apiKey) } returns 
            Result.Success(AuthToken("token", null))
        
        // When
        viewModel.authenticateWithApiKey(apiKey)
        
        // Then
        viewModel.state.value shouldBe LoginState.Success
    }
    
    @Test
    fun `login with invalid API key updates state to error`() = runTest {
        // Given
        val apiKey = "invalid-key"
        coEvery { authManager.authenticateWithApiKey(apiKey) } returns 
            Result.Error(AppError.AuthenticationError(AuthErrorCode.INVALID_CREDENTIALS, "Invalid key"))
        
        // When
        viewModel.authenticateWithApiKey(apiKey)
        
        // Then
        viewModel.state.value shouldBe instanceOf<LoginState.Error>()
    }
}
```

### Integration Testing

**Focus Areas**:
- Authentication flow from login to home screen
- Scene fetching with pagination
- Media playback with state management
- Endpoint switching with network requests
- Cache clearing and verification

### UI Testing with Compose

```kotlin
class HomeScreenTest {
    
    @get:Rule
    val composeTestRule = createComposeRule()
    
    @Test
    fun `displays scene grid when data loads successfully`() {
        // Given
        val scenes = listOf(
            Scene("1", "Scene 1", "url1", 100, 123456),
            Scene("2", "Scene 2", "url2", 200, 123457)
        )
        
        // When
        composeTestRule.setContent {
            HomeScreen(
                state = SceneListState.Success(flowOf(PagingData.from(scenes))),
                onSceneClick = {}
            )
        }
        
        // Then
        composeTestRule.onNodeWithText("Scene 1").assertExists()
        composeTestRule.onNodeWithText("Scene 2").assertExists()
    }
    
    @Test
    fun `displays skeleton loaders when loading`() {
        // When
        composeTestRule.setContent {
            HomeScreen(
                state = SceneListState.Loading,
                onSceneClick = {}
            )
        }
        
        // Then
        composeTestRule.onNodeWithTag("skeleton-loader").assertExists()
    }
}
```

### Test Coverage Goals

- **Unit Test Coverage**: Minimum 80% code coverage
- **Property Test Coverage**: All 26 correctness properties implemented
- **Integration Test Coverage**: All critical user flows
- **UI Test Coverage**: All screens and major UI interactions

### Continuous Integration

Tests should be run automatically on:
- Every commit (unit tests and property tests)
- Pull requests (full test suite including integration tests)
- Nightly builds (full test suite with extended property test iterations)

### Performance Testing

While not part of automated testing, the following should be manually verified:
- Scrolling performance with 100k+ scenes
- Memory usage during extended sessions
- Video playback smoothness
- Navigation transition timing
- Image loading and caching efficiency
