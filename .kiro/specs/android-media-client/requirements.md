# Requirements Document: Android Media Client

## Introduction

This document specifies the requirements for a native Android media client application built with Kotlin and Jetpack Compose. The application connects to a GraphQL media server to authenticate users, fetch media data (scenes, images, videos), and provide smooth media playback. The system supports both LAN and Cloudflare Tunnel endpoints with secure authentication and efficient data handling for large datasets.

## Glossary

- **Media_Client**: The Android application that consumes media from the GraphQL server
- **GraphQL_Server**: The backend server providing media data via GraphQL API
- **Scene**: A media entity containing metadata, images, and videos
- **Authentication_Manager**: Component responsible for user authentication and token management
- **Media_Player**: Component responsible for video playback using ExoPlayer
- **Image_Loader**: Component responsible for loading and caching images using Coil
- **Endpoint_Manager**: Component managing server endpoint configuration (LAN vs Cloudflare)
- **State_Manager**: ViewModel-based component managing UI state using StateFlow
- **Encrypted_Storage**: Secure storage mechanism using EncryptedSharedPreferences
- **Pagination_Manager**: Component handling cursor-based GraphQL pagination
- **API_Key**: Authentication token used for server requests
- **PiP**: Picture-in-Picture mode for video playback
- **Cloudflare_Tunnel**: Secure tunnel endpoint for remote access to the GraphQL server
- **LAN_Endpoint**: Local network endpoint for direct server access

## Requirements

### Requirement 1: User Authentication

**User Story:** As a user, I want to authenticate with the media server using either an API Key or Username/Password, so that I can securely access my media content.

#### Acceptance Criteria

1. WHEN a user provides a valid API Key, THE Authentication_Manager SHALL authenticate the user and store the token securely
2. WHEN a user provides valid Username and Password credentials, THE Authentication_Manager SHALL authenticate the user and store the resulting token securely
3. WHEN authentication succeeds, THE Authentication_Manager SHALL persist the session using Encrypted_Storage
4. WHEN authentication fails, THE Authentication_Manager SHALL return a descriptive error message to the user
5. THE Encrypted_Storage SHALL store authentication tokens using EncryptedSharedPreferences
6. WHEN the application starts, THE Authentication_Manager SHALL check for existing valid authentication tokens

### Requirement 2: Endpoint Configuration

**User Story:** As a user, I want to configure server endpoints for both LAN and Cloudflare Tunnel access, so that I can connect to my media server from different network locations.

#### Acceptance Criteria

1. WHEN a user configures a LAN endpoint, THE Endpoint_Manager SHALL validate the URL format and store it
2. WHEN a user configures a Cloudflare Tunnel endpoint, THE Endpoint_Manager SHALL validate the URL format and store it
3. THE Endpoint_Manager SHALL support switching between LAN endpoint (http://192.168.100.50:9999/graphql) and Cloudflare Tunnel endpoint
4. WHEN making API requests, THE Media_Client SHALL use the currently configured endpoint
5. WHERE LAN detection is enabled, THE Endpoint_Manager SHALL automatically prefer the LAN endpoint when available

### Requirement 3: GraphQL Communication

**User Story:** As a developer, I want the application to communicate with the GraphQL server using proper request formatting, so that all API operations work correctly.

#### Acceptance Criteria

1. WHEN making GraphQL requests, THE Media_Client SHALL send POST requests with the ApiKey header
2. WHEN making GraphQL requests, THE Media_Client SHALL include the query and variables in the JSON request body
3. WHEN a GraphQL request fails, THE Media_Client SHALL implement retry logic with exponential backoff
4. THE Media_Client SHALL use Apollo GraphQL client for all server communication
5. THE Media_Client SHALL use OkHttp as the underlying HTTP client

### Requirement 4: Scene and Image Data Retrieval

**User Story:** As a user, I want to browse scenes and images from the media server, so that I can explore my media collections smoothly.

#### Acceptance Criteria

1. WHEN fetching scenes, THE Media_Client SHALL use the allScenes GraphQL query to retrieve all video scenes
2. WHEN fetching images, THE Media_Client SHALL use the allImages GraphQL query to retrieve all images
3. THE Media_Client SHALL support large datasets containing many scenes and images
4. WHEN displaying scenes, THE Media_Client SHALL show preview/screenshot images for each scene
5. WHEN scene or image data is loading, THE Media_Client SHALL display skeleton loaders to indicate progress
6. THE Media_Client SHALL handle client-side filtering and pagination of the retrieved data

### Requirement 5: Media Display and Playback

**User Story:** As a user, I want to view images and play videos with smooth performance, so that I can enjoy my media content without interruptions.

#### Acceptance Criteria

1. WHEN displaying images, THE Image_Loader SHALL use Coil library for loading and caching
2. WHEN playing videos, THE Media_Player SHALL use Media3 ExoPlayer for playback
3. WHEN a video is playing, THE Media_Player SHALL support Picture-in-Picture mode
4. WHEN viewing media in fullscreen, THE Media_Client SHALL provide a dedicated Media Viewer screen
5. THE Media_Player SHALL provide smooth playback performance without stuttering

### Requirement 6: Application Navigation

**User Story:** As a user, I want to navigate through different screens of the application intuitively, so that I can access all features easily.

#### Acceptance Criteria

1. WHEN the application launches, THE Media_Client SHALL display a Splash Screen that checks authentication state
2. WHEN the user is not authenticated, THE Media_Client SHALL navigate to the Login Screen
3. WHEN the user is authenticated, THE Media_Client SHALL navigate to the Home Screen
4. WHEN the user selects a scene, THE Media_Client SHALL navigate to the Scene Detail Screen
5. WHEN the user selects media for fullscreen viewing, THE Media_Client SHALL navigate to the Media Viewer screen
6. THE Media_Client SHALL provide a Settings screen accessible from the Home Screen

### Requirement 7: State Management

**User Story:** As a developer, I want predictable state management using MVVM architecture, so that the UI remains consistent and testable.

#### Acceptance Criteria

1. THE State_Manager SHALL use ViewModel components for managing UI state
2. THE State_Manager SHALL expose state using StateFlow
3. THE State_Manager SHALL represent UI states as sealed classes with Loading, Success, and Error variants
4. WHEN state changes occur, THE State_Manager SHALL emit new state values to observers
5. THE Media_Client SHALL follow MVVM architecture pattern throughout the application

### Requirement 8: User Interface Design

**User Story:** As a user, I want a clean, modern interface with smooth animations, so that the application is pleasant to use.

#### Acceptance Criteria

1. THE Media_Client SHALL use Jetpack Compose for all UI components
2. THE Media_Client SHALL implement Material 3 design system
3. THE Media_Client SHALL use a dark-first theme as the default appearance
4. WHEN displaying scene collections, THE Media_Client SHALL use a responsive grid layout that adapts to phone and tablet screen sizes
5. WHEN UI transitions occur, THE Media_Client SHALL provide smooth animations
6. THE Media_Client SHALL focus on displaying media content with minimal UI chrome

### Requirement 9: Settings and Configuration

**User Story:** As a user, I want to manage application settings including endpoints, authentication, and cache, so that I can customize my experience.

#### Acceptance Criteria

1. WHEN in the Settings screen, THE Media_Client SHALL allow users to modify endpoint configuration
2. WHEN in the Settings screen, THE Media_Client SHALL allow users to switch authentication methods
3. WHEN the user requests logout, THE Authentication_Manager SHALL clear stored authentication tokens
4. WHEN the user requests cache clearing, THE Media_Client SHALL remove all cached thumbnails and data
5. THE Settings screen SHALL display current endpoint and authentication status

### Requirement 10: Secure Data Storage

**User Story:** As a user, I want my authentication credentials stored securely, so that my account remains protected.

#### Acceptance Criteria

1. THE Encrypted_Storage SHALL use Android EncryptedSharedPreferences for storing sensitive data
2. WHEN storing API keys, THE Encrypted_Storage SHALL encrypt the data before persisting
3. WHEN storing authentication tokens, THE Encrypted_Storage SHALL encrypt the data before persisting
4. WHEN retrieving encrypted data, THE Encrypted_Storage SHALL decrypt it before returning to the caller
5. THE Encrypted_Storage SHALL handle encryption failures gracefully and return appropriate errors

### Requirement 11: Offline Capabilities

**User Story:** As a user, I want thumbnail images cached locally, so that I can browse previously viewed content without network access.

#### Acceptance Criteria

1. WHERE offline caching is enabled, THE Image_Loader SHALL cache thumbnail images to local storage
2. WHEN displaying cached thumbnails, THE Image_Loader SHALL load from cache before attempting network requests
3. WHEN cache clearing is requested, THE Image_Loader SHALL remove all cached thumbnail data
4. WHERE offline caching is enabled, THE Media_Client SHALL display cached thumbnails even when network is unavailable

### Requirement 12: Error Handling and Recovery

**User Story:** As a user, I want clear error messages and recovery options when problems occur, so that I can resolve issues quickly.

#### Acceptance Criteria

1. WHEN network requests fail, THE Media_Client SHALL display user-friendly error messages
2. WHEN authentication fails, THE Media_Client SHALL provide clear feedback about the failure reason
3. WHEN errors occur, THE Media_Client SHALL provide retry options where applicable
4. WHEN the GraphQL server is unreachable, THE Media_Client SHALL detect the failure and inform the user
5. IF a network timeout occurs, THEN THE Media_Client SHALL implement retry logic with exponential backoff

### Requirement 13: Development Environment Setup

**User Story:** As a developer, I want clear setup instructions and tooling configuration, so that I can build and run the project easily.

#### Acceptance Criteria

1. THE project SHALL include a README.md file with setup instructions for Arch Linux
2. THE project SHALL include Gradle build configuration for Kotlin and Android
3. THE project SHALL be compatible with VS Code development environment
4. THE project SHALL include example GraphQL queries for testing
5. THE project SHALL use a modular architecture that supports extensibility

### Requirement 14: GraphQL Schema Integration

**User Story:** As a developer, I want GraphQL queries and models properly defined, so that server communication is type-safe and reliable.

#### Acceptance Criteria

1. THE Media_Client SHALL define the allScenes GraphQL query to fetch all video scenes with id, files (duration, basename), and paths (stream, screenshot, preview)
2. THE Media_Client SHALL define the allImages GraphQL query to fetch all images with id and paths (image, preview, thumbnail)
3. THE Media_Client SHALL authenticate using the ApiKey header (not a GraphQL mutation)
4. THE Media_Client SHALL generate Kotlin data models from GraphQL schema using Apollo codegen
5. THE Media_Client SHALL validate GraphQL responses against expected schema

### Requirement 15: Performance Optimization

**User Story:** As a user, I want the application to perform smoothly even with large media collections, so that my experience remains responsive.

#### Acceptance Criteria

1. WHEN rendering scene grids, THE Media_Client SHALL use lazy loading to render only visible items
2. WHEN loading images, THE Image_Loader SHALL implement memory and disk caching strategies
3. WHEN paginating through scenes, THE Pagination_Manager SHALL prefetch the next page before the user reaches the end
4. THE Media_Client SHALL maintain smooth 60fps scrolling performance in scene lists
5. WHEN switching between screens, THE Media_Client SHALL complete navigation transitions within 300ms
