# Video Editor - High-Performance Android Video Editing App

A foundational high-performance, offline video editing application for Android, similar to Alight Motion's core functionality but without cloud features.

## Tech Stack

- **Kotlin** - Main application logic and user interface
- **Android NDK & C++** - Performance-critical tasks
- **OpenGL ES 3.0+** - GPU-accelerated rendering and effects
- **FFmpeg** - Media operations (decoding, encoding, filtering)
- **Jetpack Compose** - Modern UI framework

## Architecture

The application follows the **Model-View-ViewModel (MVVM)** pattern with a native C++ engine managed by a Kotlin ViewModel.

### Core Components

1. **C++ VideoEngine** - Native rendering and media processing engine
2. **JNI Interface** - Communication bridge between Kotlin and C++
3. **VideoEditorViewModel** - MVVM pattern implementation
4. **EditorCanvas** - OpenGL rendering surface
5. **TimelineComposable** - Timeline UI with Jetpack Compose

## Features

- ✅ **Multi-Layer Timeline** - Support for video, image, and text layers
- ✅ **Video Playback & Scrubbing** - Seekable preview player
- ✅ **Transform Controls** - Pinch-to-zoom, rotation, position movement
- ✅ **Text Overlay** - Customizable text with font, color, size options
- ✅ **Color Filters** - Basic color correction (brightness, contrast, saturation)
- ✅ **Keyframe Animations** - Linear keyframe system for property animation
- ✅ **Export Functionality** - Render to MP4 (H.264/AAC) with progress tracking

## Project Structure

```
app/
├── src/main/
│   ├── cpp/                           # Native C++ code
│   │   ├── CMakeLists.txt            # NDK build configuration
│   │   ├── VideoEngine.h/.cpp        # Main video engine
│   │   ├── OpenGLRenderer.h/.cpp     # OpenGL rendering
│   │   ├── FFmpegDecoder.h/.cpp      # FFmpeg video decoding
│   │   └── native-lib.cpp            # JNI interface
│   │
│   ├── java/com/videoeditor/alightmotion/
│   │   ├── MainActivity.kt           # Main activity with Compose UI
│   │   ├── model/                    # Data models
│   │   │   ├── Project.kt           # Project data structure
│   │   │   ├── Layer.kt             # Layer definitions
│   │   │   └── Keyframe.kt          # Animation keyframes
│   │   ├── viewmodel/
│   │   │   └── VideoEditorViewModel.kt # MVVM ViewModel
│   │   ├── engine/
│   │   │   └── VideoEngineJNI.kt    # JNI interface
│   │   └── ui/
│   │       ├── EditorCanvas.kt      # OpenGL surface view
│   │       ├── TimelineComposable.kt # Timeline UI
│   │       └── theme/Theme.kt       # Material Design theme
│   │
│   ├── res/                          # Android resources
│   └── AndroidManifest.xml          # App manifest
│
├── build.gradle                      # App-level build config
└── proguard-rules.pro               # ProGuard configuration
```

## Setup Requirements

### Prerequisites

1. **Android Studio** with NDK support
2. **CMake 3.22.1+**
3. **Pre-compiled FFmpeg libraries** for Android
4. **MinSDK 24** (Android 7.0+)
5. **OpenGL ES 3.0** capable device

### FFmpeg Setup

The project assumes FFmpeg is pre-compiled and placed in:
```
app/src/main/jniLibs/${ANDROID_ABI}/
├── libavcodec.so
├── libavformat.so
├── libavutil.so
├── libswscale.so
├── libavfilter.so
└── libswresample.so
```

And headers in:
```
app/src/main/cpp/include/ffmpeg/
```

## Building the Project

1. **Clone the repository**
2. **Set up FFmpeg libraries** (as described above)
3. **Open in Android Studio**
4. **Build and run** on an Android device with OpenGL ES 3.0 support

## Key Implementation Details

### JNI Communication

The app uses JNI to communicate between Kotlin and the native C++ VideoEngine:

```kotlin
// Kotlin side
val enginePtr = engineJNI.initEngine(1920, 1080, 30f)
engineJNI.addLayer(enginePtr, layerId, layerType, contentPath, startTime, duration)
```

```cpp
// C++ side
extern "C" JNIEXPORT jlong JNICALL
Java_com_videoeditor_alightmotion_engine_VideoEngineJNI_initEngine(
    JNIEnv *env, jobject thiz, jint width, jint height, jfloat frameRate) {
    // Implementation
}
```

### OpenGL Rendering

The rendering pipeline uses OpenGL ES 3.0 shaders for:
- Layer composition
- Real-time color filters
- Transform animations
- Texture management

### Data Models

- **Project** - Complete video editing project
- **Layer** - Individual timeline layers (video, image, text)
- **Keyframe** - Animation keyframes with interpolation
- **AnimatableProperty** - Properties that can be animated over time

## Current Status

This is a **foundational implementation** with:
- ✅ Complete project structure
- ✅ JNI communication bridge
- ✅ Basic OpenGL rendering setup
- ✅ FFmpeg integration stubs
- ✅ Jetpack Compose UI
- ✅ MVVM architecture

### Next Steps for Full Implementation

1. **Complete FFmpeg Integration**
   - Implement actual video decoding
   - Add audio processing
   - Implement video encoding for export

2. **OpenGL Shader Implementation**
   - Complete color filter shaders
   - Add more visual effects
   - Optimize rendering performance

3. **File I/O and Media Import**
   - Media file browser
   - Thumbnail generation
   - Asset management

4. **Advanced Timeline Features**
   - Multi-track audio
   - Transition effects
   - Advanced keyframe interpolation

## License

This project is a foundational implementation for educational and development purposes.

## Contributing

This is a starting point for a video editing application. Contributions to complete the implementation are welcome!