# Implementation Plan: Android Media Client

## Overview

This implementation plan breaks down the Android Media Client into discrete, incremental coding tasks. The approach follows a bottom-up strategy, starting with core infrastructure (authentication, networking, storage), then building data and domain layers, and finally implementing the UI with Jetpack Compose. Each task builds on previous work, ensuring no orphaned code and continuous integration.

## Tasks

- [x] 1. Project setup and core infrastructure
  - Set up Android project with Gradle Kotlin DSL
  - Configure dependencies (Jetpack Compose, Material 3, Hilt, Apollo GraphQL, Coil, ExoPlayer)
  - Set up Hilt dependency injection
  - Create base package structure (data, domain, presentation, di, util)
  - Configure build.gradle.kts with required plugins and dependencies
  - _Requirements: 13.2, 13.3_

- [ ] 2. Implement secure storage layer
  - [x] 2.1 Create SecureStorage interface and EncryptedStorageImpl
    - Implement EncryptedSharedPreferences wrapper
    - Add methods for storing/retrieving auth tokens and endpoints
    - Implement clear() method for logout
    - _Requirements: 1.5, 10.1, 10.2, 10.3, 10.4_
  
  - [ ]* 2.2 Write property test for encrypted storage round-trip
    - **Property 19: Encrypted Storage Round-Trip**
    - **Validates: Requirements 10.2, 10.3, 10.4**
  
  - [ ]* 2.3 Write property test for encryption error handling
    - **Property 20: Encryption Error Handling**
    - **Validates: Requirements 10.5**
  
  - [ ]* 2.4 Write unit tests for SecureStorage edge cases
    - Test empty storage retrieval
    - Test clearing empty storage
    - _Requirements: 10.5_

- [ ] 3. Implement endpoint management
  - [ ] 3.1 Create EndpointManager interface and implementation
    - Implement URL validation for LAN and Cloudflare endpoints
    - Add endpoint switching logic
    - Implement LAN detection and auto-preference
    - Store endpoint configuration in SecureStorage
    - _Requirements: 2.1, 2.2, 2.3, 2.4, 2.5_
  
  - [ ]* 3.2 Write property test for endpoint URL validation
    - **Property 3: Endpoint URL Validation**
    - **Validates: Requirements 2.1, 2.2**
  
  - [ ]* 3.3 Write property test for endpoint switching consistency
    - **Property 4: Endpoint Switching Consistency**
    - **Validates: Requirements 2.3, 2.4**
  
  - [ ]* 3.4 Write property test for automatic LAN preference
    - **Property 5: Automatic LAN Preference**
    - **Validates: Requirements 2.5**

- [ ] 4. Set up GraphQL client and networking
  - [x] 4.1 Configure Apollo GraphQL client
    - Create ApolloClientProvider with Hilt
    - Implement AuthInterceptor for ApiKey header
    - Configure OkHttp client with timeouts
    - Wire up EndpointManager for dynamic server URL
    - _Requirements: 3.1, 3.2, 3.4, 3.5_
  
  - [x] 4.2 Define GraphQL schema and queries
    - Create schema.graphqls file based on server schema
    - Define GetAllScenes query (allScenes with id, files, paths)
    - Define GetAllImages query (allImages with id, paths)
    - Note: Authentication uses ApiKey header, not GraphQL mutation
    - Run Apollo codegen to generate Kotlin models
    - _Requirements: 14.1, 14.2, 14.3, 14.4_
  
  - [ ] 4.3 Implement retry logic with exponential backoff
    - Create RetryPolicy class
    - Implement execute() method with exponential backoff
    - Add to Apollo client as interceptor
    - _Requirements: 3.3, 12.5_
  
  - [ ]* 4.4 Write property test for GraphQL request format
    - **Property 6: GraphQL Request Format**
    - **Validates: Requirements 3.1, 3.2**
  
  - [ ]* 4.5 Write property test for network retry with exponential backoff
    - **Property 7: Network Retry with Exponential Backoff**
    - **Validates: Requirements 3.3, 12.5**
  
  - [ ]* 4.6 Write property test for GraphQL response validation
    - **Property 24: GraphQL Response Validation**
    - **Validates: Requirements 14.5**

- [ ] 5. Checkpoint - Ensure networking layer tests pass
  - Ensure all tests pass, ask the user if questions arise.

- [ ] 6. Implement authentication system
  - [ ] 6.1 Create domain models for authentication
    - Define AuthToken data class
    - Define AuthResult sealed class
    - Define AuthErrorCode enum
    - _Requirements: 1.1, 1.2, 1.4_
  
  - [ ] 6.2 Create AuthenticationManager interface and implementation
    - Implement authenticateWithApiKey()
    - Implement authenticateWithCredentials()
    - Implement getCurrentToken() and isAuthenticated()
    - Implement logout() with token clearing
    - Wire up SecureStorage for token persistence
    - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.6, 9.3_
  
  - [ ]* 6.3 Write property test for authentication persistence
    - **Property 1: Authentication Persistence**
    - **Validates: Requirements 1.1, 1.2, 1.3**
  
  - [ ]* 6.4 Write property test for authentication failure feedback
    - **Property 2: Authentication Failure Feedback**
    - **Validates: Requirements 1.4, 12.2**
  
  - [ ]* 6.5 Write property test for logout token clearing
    - **Property 17: Logout Token Clearing**
    - **Validates: Requirements 9.3**
  
  - [ ]* 6.6 Write unit tests for authentication edge cases
    - Test empty API key
    - Test empty username/password
    - Test network timeout during auth
    - _Requirements: 1.4, 12.2_

- [ ] 7. Implement domain models and mappers
  - [x] 7.1 Create domain models
    - Define Scene data class (id, files, paths)
    - Define SceneFiles data class (duration, basename)
    - Define ScenePaths data class (stream, screenshot, preview)
    - Define MediaImage data class (id, paths)
    - Define ImagePaths data class (image, preview, thumbnail)
    - Define User data class
    - _Requirements: 4.1, 4.2, 4.4, 5.4_
  
  - [ ] 7.2 Create mapper extensions
    - Implement GraphQL response to domain model mappers
    - Add toScene() extension for GetAllScenesQuery.AllScene
    - Add toMediaImage() extension for GetAllImagesQuery.AllImage
    - _Requirements: 14.4, 14.5_

- [ ] 8. Implement repository layer
  - [x] 8.1 Create SceneRepository interface and implementation
    - Define getAllScenes() returning Result<List<Scene>>
    - Define getSceneById() returning Result<Scene>
    - Define refreshScenes() method
    - Implement caching strategy for scenes
    - _Requirements: 4.1, 4.3_
  
  - [x] 8.2 Create ImageRepository interface and implementation
    - Define getAllImages() returning Result<List<MediaImage>>
    - Define getImageById() returning Result<MediaImage>
    - Define refreshImages() method
    - Implement caching strategy for images
    - _Requirements: 4.2, 4.3_
  
  - [ ]* 8.3 Write unit tests for repository implementations
    - Test successful data fetching
    - Test error handling
    - Test caching behavior
    - Test empty result sets
    - _Requirements: 4.1, 4.2, 4.3_

- [ ] 9. Implement image loading and caching
  - [ ] 9.1 Create ImageLoaderProvider with Coil configuration
    - Configure memory cache (25% of available memory)
    - Configure disk cache (512 MB)
    - Set up cache directory
    - Provide ImageLoader via Hilt
    - _Requirements: 5.1, 11.1, 11.2, 15.2_
  
  - [ ] 9.2 Implement cache management
    - Add clearCache() method to CacheManager
    - Implement cache size monitoring
    - _Requirements: 9.4, 11.3_
  
  - [ ]* 9.3 Write property test for cache-first image loading
    - **Property 21: Cache-First Image Loading**
    - **Validates: Requirements 11.2, 15.2**
  
  - [ ]* 9.4 Write property test for offline cached image display
    - **Property 22: Offline Cached Image Display**
    - **Validates: Requirements 11.4**
  
  - [ ]* 9.5 Write property test for cache clearing completeness
    - **Property 18: Cache Clearing Completeness**
    - **Validates: Requirements 9.4, 11.3**

- [ ] 10. Checkpoint - Ensure data layer tests pass
  - Ensure all tests pass, ask the user if questions arise.

- [ ] 11. Implement UI state management
  - [x] 11.1 Create UI state sealed classes
    - Define UiState<T> sealed class (Loading, Success, Error)
    - Define SceneListState sealed class
    - Define SceneDetailState sealed class
    - Define LoginState sealed class
    - _Requirements: 7.3_
  
  - [x] 11.2 Create error handling utilities
    - Define AppError sealed class hierarchy
    - Define Result<T> wrapper
    - Implement toUserMessage() extension for AppError
    - _Requirements: 12.1, 12.2, 12.3, 12.4_
  
  - [ ]* 11.3 Write property test for state change observability
    - **Property 14: State Change Observability**
    - **Validates: Requirements 7.4**

- [ ] 12. Implement Material 3 theme
  - [ ] 12.1 Create theme configuration
    - Define Color scheme (dark-first theme)
    - Define Typography using Material 3
    - Define Shapes
    - Create MediaClientTheme composable
    - _Requirements: 8.2, 8.3_
  
  - [ ] 12.2 Create common UI components
    - Create LoadingIndicator composable
    - Create ErrorMessage composable
    - Create SkeletonLoader composable
    - Create SceneCard composable
    - _Requirements: 4.5, 8.6_

- [ ] 13. Implement ViewModels
  - [ ] 13.1 Create SplashViewModel
    - Check authentication state on init
    - Emit navigation destination (Login or Home)
    - _Requirements: 1.6, 6.1_
  
  - [x] 13.2 Create LoginViewModel
    - Implement authenticateWithApiKey()
    - Implement authenticateWithCredentials()
    - Manage LoginState with StateFlow
    - Handle endpoint configuration
    - _Requirements: 1.1, 1.2, 1.4, 2.1, 2.2_
  
  - [x] 13.3 Create HomeViewModel
    - Load all scenes using SceneRepository
    - Load all images using ImageRepository
    - Manage scenes state with StateFlow<UiState<List<Scene>>>
    - Manage images state with StateFlow<UiState<List<MediaImage>>>
    - Implement refresh functionality for both scenes and images
    - Implement client-side filtering/search if needed
    - _Requirements: 4.1, 4.2, 4.4, 4.6_
  
  - [ ] 13.4 Create SceneDetailViewModel
    - Load scene by ID from SceneRepository
    - Manage scene state with StateFlow<UiState<Scene>>
    - Expose video stream URL and preview/screenshot paths
    - _Requirements: 5.4_
  
  - [ ] 13.5 Create SettingsViewModel
    - Manage endpoint configuration
    - Handle authentication method switching
    - Implement logout
    - Implement cache clearing
    - _Requirements: 9.1, 9.2, 9.3, 9.4_
  
  - [ ]* 13.6 Write unit tests for all ViewModels
    - Test state transitions
    - Test error handling
    - Test loading states
    - _Requirements: 7.1, 7.2, 7.3, 7.4_

- [ ] 14. Implement Splash Screen
  - [x] 14.1 Create SplashScreen composable
    - Display app logo/branding
    - Observe SplashViewModel state
    - Navigate to Login or Home based on auth state
    - _Requirements: 6.1, 6.2, 6.3_
  
  - [ ]* 14.2 Write UI test for splash screen navigation
    - Test navigation to Login when not authenticated
    - Test navigation to Home when authenticated
    - _Requirements: 6.1, 6.2, 6.3_

- [ ] 15. Implement Login Screen
  - [x] 15.1 Create LoginScreen composable
    - Create endpoint configuration UI
    - Create auth method selector (API Key vs Credentials)
    - Create API Key input form
    - Create Username/Password input form
    - Display loading state and errors
    - Navigate to Home on success
    - _Requirements: 1.1, 1.2, 1.4, 2.1, 2.2, 6.2_
  
  - [ ]* 15.2 Write UI tests for login screen
    - Test API key authentication flow
    - Test credentials authentication flow
    - Test error display
    - _Requirements: 1.1, 1.2, 1.4_

- [ ] 16. Implement Home Screen with scene and image grid
  - [x] 16.1 Create HomeScreen composable
    - Create tabs or sections for Scenes and Images
    - Create responsive grid layout using LazyVerticalGrid for both
    - Display scene cards with preview/screenshot thumbnails
    - Display image cards with thumbnail images
    - Implement pull-to-refresh for both scenes and images
    - Handle loading state with skeleton loaders
    - Handle error state with retry option
    - Navigate to SceneDetail on scene card click
    - Navigate to ImageViewer on image card click
    - Add Settings navigation button
    - _Requirements: 4.4, 4.5, 6.4, 6.6, 8.4, 15.1_
  
  - [ ]* 16.2 Write property test for scene thumbnail display
    - **Property 10: Scene Thumbnail Display**
    - **Validates: Requirements 4.4**
  
  - [ ]* 16.3 Write property test for responsive grid layout
    - **Property 15: Responsive Grid Layout**
    - **Validates: Requirements 8.4**
  
  - [ ]* 16.4 Write property test for lazy rendering of grid items
    - **Property 25: Lazy Rendering of Grid Items**
    - **Validates: Requirements 15.1**
  
  - [ ]* 16.5 Write UI tests for home screen
    - Test scene grid display
    - Test skeleton loaders during loading
    - Test error state display
    - Test navigation to scene detail
    - _Requirements: 4.4, 4.5, 6.4_

- [ ] 17. Checkpoint - Ensure core screens work
  - Ensure all tests pass, ask the user if questions arise.

- [ ] 18. Implement Scene Detail Screen
  - [ ] 18.1 Create SceneDetailScreen composable
    - Display scene metadata (basename, duration from files)
    - Display preview/screenshot image
    - Add play button to start video playback
    - Handle loading state
    - Handle error state
    - Navigate to VideoPlayer with stream URL on play button click
    - _Requirements: 5.4, 6.5_
  
  - [ ]* 18.2 Write property test for scene selection navigation
    - **Property 12: Scene Selection Navigation**
    - **Validates: Requirements 6.4**
  
  - [ ]* 18.3 Write property test for media viewer navigation
    - **Property 13: Media Viewer Navigation**
    - **Validates: Requirements 6.5**
  
  - [ ]* 18.4 Write UI tests for scene detail screen
    - Test metadata display
    - Test image gallery
    - Test video list
    - Test navigation to media viewer
    - _Requirements: 5.4, 6.5_

- [ ] 19. Implement video playback with ExoPlayer
  - [ ] 19.1 Create VideoPlayerManager
    - Configure ExoPlayer with optimal buffer settings
    - Implement playVideo() method
    - Handle player lifecycle
    - _Requirements: 5.2, 5.5_
  
  - [ ] 19.2 Create VideoPlayer composable
    - Wrap PlayerView in AndroidView
    - Handle player disposal
    - Implement playback controls
    - _Requirements: 5.2, 5.5_
  
  - [ ] 19.3 Implement Picture-in-Picture support
    - Configure PiP params in Activity
    - Handle PiP mode transitions
    - Maintain playback during PiP
    - _Requirements: 5.3_
  
  - [ ]* 19.4 Write property test for Picture-in-Picture support
    - **Property 11: Picture-in-Picture Support**
    - **Validates: Requirements 5.3**
  
  - [ ]* 19.5 Write unit tests for video player
    - Test player initialization
    - Test playback start/stop
    - Test error handling
    - _Requirements: 5.2, 5.3_

- [ ] 20. Implement Media Viewer Screen
  - [ ] 20.1 Create MediaViewerScreen composable
    - Display fullscreen images using Coil
    - Display fullscreen videos using VideoPlayer
    - Implement pinch-to-zoom for images
    - Add close button
    - Handle back navigation
    - _Requirements: 5.4, 6.5_
  
  - [ ]* 20.2 Write UI tests for media viewer
    - Test image display
    - Test video playback
    - Test navigation back
    - _Requirements: 5.4, 6.5_

- [ ] 21. Implement Settings Screen
  - [ ] 21.1 Create SettingsScreen composable
    - Display current endpoint configuration
    - Add endpoint editing UI
    - Display current authentication method
    - Add authentication method switcher
    - Add logout button
    - Add clear cache button
    - Display current auth status
    - _Requirements: 9.1, 9.2, 9.3, 9.4, 9.5_
  
  - [ ]* 21.2 Write property test for settings modification persistence
    - **Property 16: Settings Modification Persistence**
    - **Validates: Requirements 9.1, 9.2**
  
  - [ ]* 21.3 Write UI tests for settings screen
    - Test endpoint modification
    - Test auth method switching
    - Test logout
    - Test cache clearing
    - _Requirements: 9.1, 9.2, 9.3, 9.4_

- [ ] 22. Implement navigation graph
  - [x] 22.1 Create navigation setup
    - Define Screen sealed class with routes
    - Create AppNavigation composable
    - Set up NavHost with all screens
    - Configure navigation arguments
    - _Requirements: 6.1, 6.2, 6.3, 6.4, 6.5, 6.6_
  
  - [ ]* 22.2 Write property test for navigation transition performance
    - **Property 26: Navigation Transition Performance**
    - **Validates: Requirements 15.5**
  
  - [ ]* 22.3 Write integration tests for navigation flows
    - Test splash to login flow
    - Test splash to home flow
    - Test home to detail flow
    - Test detail to viewer flow
    - _Requirements: 6.1, 6.2, 6.3, 6.4, 6.5_

- [ ] 23. Implement error handling and user feedback
  - [ ] 23.1 Add error handling throughout the app
    - Implement error state UI in all screens
    - Add retry buttons where applicable
    - Display user-friendly error messages
    - _Requirements: 12.1, 12.2, 12.3, 12.4_
  
  - [ ]* 23.2 Write property test for network error user feedback
    - **Property 23: Network Error User Feedback**
    - **Validates: Requirements 12.1, 12.3**
  
  - [ ]* 23.3 Write integration tests for error scenarios
    - Test network timeout handling
    - Test server unreachable handling
    - Test authentication failure handling
    - _Requirements: 12.1, 12.2, 12.3, 12.4_

- [ ] 24. Checkpoint - Ensure all features work end-to-end
  - Ensure all tests pass, ask the user if questions arise.

- [ ] 25. Create project documentation
  - [ ] 25.1 Write README.md
    - Add project overview
    - Add Arch Linux setup instructions
    - Add Kotlin/Android SDK installation steps
    - Add VS Code configuration guide
    - Add build and run instructions
    - Add GraphQL endpoint configuration
    - _Requirements: 13.1, 13.3_
  
  - [ ] 25.2 Add example GraphQL queries
    - Create examples/ directory
    - Add example allScenes query with proper structure
    - Add example allImages query with proper structure
    - Document ApiKey header authentication approach
    - _Requirements: 13.4_
  
  - [ ] 25.3 Document architecture and code organization
    - Add ARCHITECTURE.md explaining module structure
    - Document MVVM pattern usage
    - Document dependency injection setup
    - _Requirements: 13.5_

- [ ] 26. Final integration and polish
  - [ ] 26.1 Run full test suite
    - Execute all unit tests
    - Execute all property-based tests (100+ iterations each)
    - Execute all integration tests
    - Execute all UI tests
    - Verify test coverage meets 80% goal
    - _Requirements: All_
  
  - [ ] 26.2 Performance optimization
    - Profile app with large datasets
    - Optimize image loading
    - Optimize pagination prefetch
    - Verify smooth scrolling
    - _Requirements: 4.3, 15.1, 15.2, 15.3, 15.4_
  
  - [ ] 26.3 Final polish
    - Review all UI animations
    - Verify Material 3 theming consistency
    - Test on different screen sizes
    - Test with real GraphQL server
    - _Requirements: 8.1, 8.2, 8.3, 8.4, 8.5_

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation
- Property tests validate universal correctness properties (minimum 100 iterations each)
- Unit tests validate specific examples and edge cases
- The implementation follows a bottom-up approach: infrastructure → data → domain → presentation
- All code should be written in Kotlin following Android best practices
- Use Jetpack Compose for all UI components
- Follow MVVM architecture throughout
