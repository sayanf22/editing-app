#include "FFmpegDecoder.h"
#include <android/log.h>

#define LOG_TAG "FFmpegDecoder"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

FFmpegDecoder::FFmpegDecoder()
    : m_formatContext(nullptr)
    , m_codecContext(nullptr)
    , m_swsContext(nullptr)
    , m_frame(nullptr)
    , m_frameRGB(nullptr)
    , m_buffer(nullptr)
    , m_videoStreamIndex(-1)
    , m_width(0)
    , m_height(0) {
    
    LOGI("FFmpegDecoder constructor");
}

FFmpegDecoder::~FFmpegDecoder() {
    LOGI("FFmpegDecoder destructor");
    cleanup();
}

bool FFmpegDecoder::initialize() {
    LOGI("Initializing FFmpeg decoder (stub implementation)");
    
#ifdef DISABLE_FFMPEG
    LOGI("FFmpeg disabled for initial build");
    return true;
#else
    // Real FFmpeg initialization would go here
    LOGI("FFmpeg decoder initialized successfully");
    return true;
#endif
}

bool FFmpegDecoder::loadVideo(const char* videoPath) {
    LOGI("Loading video: %s (stub implementation)", videoPath);
    
#ifdef DISABLE_FFMPEG
    // Stub implementation - just return success
    m_width = 1920;
    m_height = 1080;
    return true;
#else
    // Real FFmpeg video loading would go here
    return false;
#endif
}

bool FFmpegDecoder::seekTo(long timeMs) {
    LOGI("Seeking to: %ld ms (stub implementation)", timeMs);
    
#ifdef DISABLE_FFMPEG
    return true;
#else
    // Real FFmpeg seeking would go here
    return false;
#endif
}

bool FFmpegDecoder::decodeFrame(uint8_t** frameData, int* width, int* height) {
#ifdef DISABLE_FFMPEG
    // Stub implementation - return dummy frame data
    static uint8_t dummyFrame[4] = {255, 255, 255, 255}; // White pixel
    *frameData = dummyFrame;
    *width = 1;
    *height = 1;
    return false; // Return false to indicate no real frame
#else
    // Real FFmpeg frame decoding would go here
    return false;
#endif
}

int FFmpegDecoder::getWidth() const {
    return m_width;
}

int FFmpegDecoder::getHeight() const {
    return m_height;
}

long FFmpegDecoder::getDuration() const {
#ifdef DISABLE_FFMPEG
    return 30000; // 30 seconds dummy duration
#else
    // Real duration calculation would go here
    return 0;
#endif
}

void FFmpegDecoder::cleanup() {
    LOGI("Cleaning up FFmpeg decoder (stub implementation)");
    
#ifdef DISABLE_FFMPEG
    // Nothing to cleanup in stub implementation
#else
    // Real FFmpeg cleanup would go here
#endif
    
    m_videoStreamIndex = -1;
    m_width = 0;
    m_height = 0;
}