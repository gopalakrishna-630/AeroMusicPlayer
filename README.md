# Aero Music Player 🎵

A premium, modern, Spotify-inspired music player built entirely in JavaFX. 

Aero Music Player is designed to be a lightweight but fully-featured local music player that doesn't compromise on aesthetics. It features a rich dark-mode UI, floating card-style song lists, and seamless background state persistence.

## ✨ Key Features

- **Modern Dark UI**: A luxurious, high-contrast `#0f172a` slate theme with perfectly aligned, minimalist playback controls and micro-animations.
- **Card-Style Layout**: Songs are displayed as floating, rounded cards with hover effects rather than generic spreadsheet rows.
- **Instant Persistence**: Your music library and favorites are silently saved to a local background file (`~/.aero_music_library.txt`). The next time you launch the app, your entire library is instantly re-hydrated without needing to scan your folders again.
- **Recursive Folder Scanning**: Point the app at a massive root folder (like `Downloads`), and it will recursively dig through every single sub-folder to find all your `.mp3` and `.wav` files.
- **Real Metadata Extraction**: Powered by `jaudiotagger`, the app instantly rips the exact track duration, title, and artist tags directly out of the internal MP3 file headers.
- **Queue Management**: Features a collapsible "Up Next" queue panel that you can toggle from the bottom bar or the View menu.

## 🚀 Getting Started

### Prerequisites
- **Java JDK 17** or higher
- **Maven**
- *Note for Linux users:* Ensure you have proper audio codecs installed (e.g., `libavcodec` / `gstreamer`) if you encounter native JavaFX Media exceptions.

### Running the App

Aero Music is built with Maven and utilizes the `javafx-maven-plugin`. You do not need to manually configure module paths if you use Maven.

To compile and launch the application directly from the terminal, simply run:

```bash
mvn clean compile javafx:run
```

## 🛠️ Tech Stack

- **Framework:** JavaFX 21.0.2
- **Build Tool:** Maven
- **Audio Engine:** JavaFX `MediaPlayer`
- **Metadata Parsing:** `jaudiotagger` (v3.0.1)
- **Styling:** Vanilla JavaFX CSS

## 📂 Project Structure

- `com.musicplayer.model`: Core data objects (`Song`, `Playlist`).
- `com.musicplayer.service`: Background logic engines.
  - `LibraryService`: Handles recursive folder scanning, `jaudiotagger` ID3 parsing, and file IO persistence.
  - `MusicPlayerService`: Handles the JavaFX `MediaPlayer` lifecycle, queuing, and volume/seek tracking.
- `com.musicplayer.controller`: UI bridging and bindings (`MainController`).
- `src/main/resources`: Contains `main.fxml` and the rich `style.css`.
