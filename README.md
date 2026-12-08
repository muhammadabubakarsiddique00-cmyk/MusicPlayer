
# Music Player 🎵

A simple Android Music Player application built using Kotlin and XML. It automatically discovers audio files stored on the device and provides a clean interface for playing music.

## Features

- Automatically loads local audio files
- Search songs by title and artist
- Play and pause music
- Next and previous song controls
- Skip forward and backward by 10 seconds
- SeekBar for music progress
- Background music playback
- Media notification with playback controls

## Technologies Used

- Kotlin
- XML (Android Views)
- MVVM Architecture
- Media3 ExoPlayer
- MediaSessionService
- MediaStore
- RecyclerView
- ViewBinding

## Architecture

The application follows the Model-View-ViewModel (MVVM) architecture.

## Requirements

- Android Studio
- Minimum Android SDK: 24
- Android device or emulator

## Installation

1. Clone this repository:
   ```bash
   git clone https://github.com/muhammadabubakarsiddique00-cmyk/MusicPlayer.git
   ```
2. Open the project in Android Studio.
3. Allow Gradle to sync.
4. Run the application on your Android device.

## Developer

Muhammad Abubakar Siddique

---

**Built with Kotlin ❤️**


## App Screenshots

### 1. Music Player Main Screen
Displays the overall music player interface and local music library.

![Music Player Main Screen](app/src/main/screenshots/musicplayer1.jfif)

### 2. Search Feature
Search for your favourite songs easily using the built-in search feature.

![Search Feature](app/src/main/screenshots/musicplayer2.jfif)

### 3. Lock Screen Media Controls
Control music playback directly from the phone's lock screen, even when the app is closed.

![Lock Screen Media Controls](app/src/main/screenshots/musicplayer3.jfif)

### 4. Quick Settings Media Controls
Access music playback controls from the notification panel alongside Wi-Fi, Bluetooth, and other quick settings.

![Quick Settings Media Controls](app/src/main/screenshots/musicplayer4.jfif)
