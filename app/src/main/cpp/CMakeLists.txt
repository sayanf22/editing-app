cmake_minimum_required(VERSION 3.22.1)

project("videoeditor")

# Set C++ standard
set(CMAKE_CXX_STANDARD 17)

# Add our native library
add_library(
    videoeditor
    SHARED
    native-lib.cpp
    VideoEngine.cpp
    FFmpegDecoder.cpp
    OpenGLRenderer.cpp
)

# Include directories
target_include_directories(videoeditor PRIVATE
    ${CMAKE_SOURCE_DIR}
    ${CMAKE_SOURCE_DIR}/include
)

# Find required libraries
find_library(log-lib log)
find_library(android-lib android)
find_library(gles2-lib GLESv2)
find_library(gles3-lib GLESv3)
find_library(egl-lib EGL)

# FFmpeg library configuration (commented out for initial build)
# Uncomment these when FFmpeg libraries are available
# set(FFMPEG_LIB_DIR ${CMAKE_SOURCE_DIR}/../jniLibs/${ANDROID_ABI})
# set(FFMPEG_INCLUDE_DIR ${CMAKE_SOURCE_DIR}/include/ffmpeg)

# Add FFmpeg libraries (commented out for initial build)
# add_library(avcodec SHARED IMPORTED)
# set_target_properties(avcodec PROPERTIES IMPORTED_LOCATION
#     ${FFMPEG_LIB_DIR}/libavcodec.so)

# Link libraries
target_link_libraries(
    videoeditor
    
    # Android system libraries
    ${log-lib}
    ${android-lib}
    
    # OpenGL ES libraries
    ${gles2-lib}
    ${gles3-lib}
    ${egl-lib}
    
    # FFmpeg libraries (commented out for initial build)
    # avcodec
    # avformat
    # avutil
    # swscale
    # avfilter
    # swresample
)

# Add FFmpeg include directories (commented out for initial build)
# target_include_directories(videoeditor PRIVATE ${FFMPEG_INCLUDE_DIR})

# Compiler flags
target_compile_options(videoeditor PRIVATE
    -Wall
    -Wextra
    -O3
    -ffast-math
    -DANDROID_NDK
    -DDISABLE_FFMPEG  # Define to disable FFmpeg for initial build
)

# Enable NEON optimization for ARM
if(ANDROID_ABI STREQUAL "arm64-v8a" OR ANDROID_ABI STREQUAL "armeabi-v7a")
    target_compile_options(videoeditor PRIVATE -mfpu=neon)
endif()