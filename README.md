# Media Client - Android App

A native Kotlin Android application for browsing and playing media from a GraphQL server.

## Features

- 🔐 Secure authentication with API Key
- 🎬 Browse video scenes with thumbnails
- 🖼️ Browse images in a grid
- 🎥 Video playback with ExoPlayer
- 🌙 Dark theme by default
- 📱 Material 3 design

## Setup Instructions (Arch Linux)

### Prerequisites

```bash
# Install JDK 17
sudo pacman -S jdk17-openjdk

# Set Java 17 as default
sudo archlinux-java set java-17-openjdk

# Install Android SDK (via AUR)
yay -S android-sdk android-sdk-platform-tools android-sdk-build-tools
```

### Building the App

```bash
# Build debug APK
./gradlew assembleDebug

# Install on connected device
./gradlew installDebug

# Build and install in one command
./gradlew installDebug
```

### Testing on Android Device

1. **Enable Developer Options:**
   - Go to Settings → About Phone
   - Tap "Build Number" 7 times

2. **Enable USB Debugging:**
   - Settings → Developer Options → USB Debugging (ON)

3. **Connect Device:**
   ```bash
   # Check if device is connected
   adb devices
   
   # Should show your device like:
   # List of devices attached
   # ABC123XYZ    device
   ```

4. **Install and Run:**
   ```bash
   ./gradlew installDebug
   ```

## Configuration

### Server Endpoint

Default endpoint: `http://192.168.100.50:9999/graphql`

You can change this in the login screen.

### API Key

Enter your GraphQL server API key in the login screen.

## GraphQL Queries

The app uses these queries:

**Get All Scenes:**
```graphql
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
```

**Get All Images:**
```graphql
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
```

## Project Structure

```
app/src/main/kotlin/com/mediaclient/
├── data/
│   ├── local/          # Encrypted storage
│   ├── remote/         # GraphQL client, interceptors
│   └── repository/     # Repository implementations
├── domain/
│   ├── model/          # Domain entities
│   └── repository/     # Repository interfaces
├── presentation/
│   ├── home/           # Home screen with scenes/images
│   ├── login/          # Login screen
│   ├── navigation/     # Navigation setup
│   ├── splash/         # Splash screen
│   └── theme/          # Material 3 theme
└── di/                 # Dependency injection modules
```

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Architecture:** MVVM
- **DI:** Hilt
- **Networking:** Apollo GraphQL + OkHttp
- **Image Loading:** Coil
- **Video Playback:** Media3 ExoPlayer
- **Security:** EncryptedSharedPreferences

## Development

### VS Code Setup

Install these extensions:
- Kotlin Language
- Gradle for Java
- Android iOS Emulator (optional)

### Useful Commands

```bash
# Clean build
./gradlew clean

# Run tests
./gradlew test

# Check for updates
./gradlew dependencyUpdates

# View all tasks
./gradlew tasks
```

## Troubleshooting

### Build Fails

```bash
# Clean and rebuild
./gradlew clean assembleDebug
```

### Device Not Detected

```bash
# Restart ADB server
adb kill-server
adb start-server
adb devices
```

### Permission Denied on gradlew

```bash
chmod +x gradlew
```

## Next Steps

- [ ] Add scene detail screen with video player
- [ ] Add image viewer with fullscreen support
- [ ] Implement settings screen
- [ ] Add offline caching
- [ ] Implement PiP for video playback
- [ ] Add search/filter functionality

## License

MIT
