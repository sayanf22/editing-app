#include "VideoEngine.h"
#include "OpenGLRenderer.h"
#include "FFmpegDecoder.h"
#include <android/log.h>
#include <algorithm>
#include <chrono>

#define LOG_TAG "VideoEngine"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

VideoEngine::VideoEngine()
    : m_width(1920)
    , m_height(1080)
    , m_frameRate(30.0f)
    , m_isPlaying(false)
    , m_currentTimeMs(0)
    , m_exportProgress(0.0f)
    , m_nextLayerHandle(1)
    , m_shouldStopRender(false) {
    
    LOGI("VideoEngine constructor");
}

VideoEngine::~VideoEngine() {
    LOGI("VideoEngine destructor");
    destroy();
}

bool VideoEngine::initialize(int width, int height, float frameRate) {
    LOGI("Initializing VideoEngine: %dx%d @ %.2f fps", width, height, frameRate);
    
    m_width = width;
    m_height = height;
    m_frameRate = frameRate;
    
    // Initialize OpenGL renderer
    m_renderer = std::make_unique<OpenGLRenderer>();
    if (!m_renderer->initialize(width, height)) {
        LOGE("Failed to initialize OpenGL renderer");
        return false;
    }
    
    // Initialize FFmpeg decoder
    m_decoder = std::make_unique<FFmpegDecoder>();
    if (!m_decoder->initialize()) {
        LOGE("Failed to initialize FFmpeg decoder");
        return false;
    }
    
    // Start render thread
    m_shouldStopRender = false;
    m_renderThread = std::thread(&VideoEngine::renderLoop, this);
    
    LOGI("VideoEngine initialized successfully");
    return true;
}

void VideoEngine::destroy() {
    LOGI("Destroying VideoEngine");
    
    // Stop render thread
    m_shouldStopRender = true;
    if (m_renderThread.joinable()) {
        m_renderThread.join();
    }
    
    // Cleanup layers
    {
        std::lock_guard<std::mutex> lock(m_layersMutex);
        m_layers.clear();
    }
    
    // Cleanup components
    m_renderer.reset();
    m_decoder.reset();
    
    LOGI("VideoEngine destroyed");
}

bool VideoEngine::loadVideo(const char* videoPath) {
    LOGI("Loading video: %s", videoPath);
    
    if (!m_decoder) {
        LOGE("Decoder not initialized");
        return false;
    }
    
    bool success = m_decoder->loadVideo(videoPath);
    if (success) {
        LOGI("Video loaded successfully");
    } else {
        LOGE("Failed to load video");
    }
    
    return success;
}

long VideoEngine::addLayer(const char* layerId, int layerType, const char* contentPath,
                          long startTimeMs, long durationMs) {
    LOGI("Adding layer: %s, type: %d, path: %s", layerId, layerType, 
         contentPath ? contentPath : "null");
    
    std::lock_guard<std::mutex> lock(m_layersMutex);
    
    long handle = m_nextLayerHandle++;
    std::string path = contentPath ? contentPath : "";
    
    auto layer = std::make_shared<LayerData>(handle, layerId, layerType, path,
                                           startTimeMs, durationMs);
    
    m_layers.push_back(layer);
    sortLayersByZIndex();
    
    // Load content for the layer if needed
    if (layerType == 0 || layerType == 1) { // Video or image
        if (m_renderer && !path.empty()) {
            layer->textureId = m_renderer->loadTexture(path.c_str());
            layer->isTextureLoaded = (layer->textureId != 0);
        }
    }
    
    LOGI("Layer added with handle: %ld", handle);
    return handle;
}

void VideoEngine::removeLayer(long layerHandle) {
    LOGI("Removing layer: %ld", layerHandle);
    
    std::lock_guard<std::mutex> lock(m_layersMutex);
    
    auto it = std::find_if(m_layers.begin(), m_layers.end(),
                          [layerHandle](const std::shared_ptr<LayerData>& layer) {
                              return layer->handle == layerHandle;
                          });
    
    if (it != m_layers.end()) {
        // Cleanup OpenGL resources
        if (m_renderer && (*it)->textureId != 0) {
            m_renderer->deleteTexture((*it)->textureId);
        }
        
        m_layers.erase(it);
        LOGI("Layer removed successfully");
    } else {
        LOGE("Layer not found: %ld", layerHandle);
    }
}

void VideoEngine::updateLayerTransform(long layerHandle, float x, float y,
                                     float scaleX, float scaleY, float rotation, float opacity) {
    std::lock_guard<std::mutex> lock(m_layersMutex);
    
    auto layer = findLayer(layerHandle);
    if (layer) {
        layer->x = x;
        layer->y = y;
        layer->scaleX = scaleX;
        layer->scaleY = scaleY;
        layer->rotation = rotation;
        layer->opacity = opacity;
    }
}

void VideoEngine::play() {
    LOGI("Starting playback");
    m_isPlaying = true;
}

void VideoEngine::pause() {
    LOGI("Pausing playback");
    m_isPlaying = false;
}

void VideoEngine::seekTo(long timeMs) {
    LOGI("Seeking to: %ld ms", timeMs);
    m_currentTimeMs = timeMs;
    
    // Seek all video decoders to the new time
    if (m_decoder) {
        m_decoder->seekTo(timeMs);
    }
}

void VideoEngine::setFilter(long layerHandle, int filterType, float intensity) {
    LOGI("Setting filter: layer %ld, type %d, intensity %.2f", 
         layerHandle, filterType, intensity);
    
    std::lock_guard<std::mutex> lock(m_layersMutex);
    
    auto layer = findLayer(layerHandle);
    if (layer) {
        layer->filterType = filterType;
        layer->filterIntensity = intensity;
    }
}

void VideoEngine::setSurface(JNIEnv* env, jobject surface) {
    if (m_renderer) {
        m_renderer->setSurface(env, surface);
    }
}

void VideoEngine::renderFrame() {
    if (!m_renderer) return;
    
    std::lock_guard<std::mutex> lock(m_layersMutex);
    
    // Clear the frame
    m_renderer->clear();
    
    // Render all active layers
    long currentTime = m_currentTimeMs;
    for (const auto& layer : m_layers) {
        // Check if layer is active at current time
        if (currentTime >= layer->startTimeMs && 
            currentTime < layer->startTimeMs + layer->durationMs) {
            
            m_renderer->renderLayer(layer.get(), currentTime);
        }
    }
    
    // Present the frame
    m_renderer->present();
}

bool VideoEngine::exportProject(const char* outputPath, int width, int height,
                               float frameRate, int bitrate) {
    LOGI("Starting export to: %s (%dx%d @ %.2f fps, %d bps)", 
         outputPath, width, height, frameRate, bitrate);
    
    // This is a stub implementation
    // In a real implementation, this would:
    // 1. Set up FFmpeg encoder with the specified parameters
    // 2. Render each frame of the composition
    // 3. Encode and write to the output file
    // 4. Update progress via m_exportProgress
    
    m_exportProgress = 0.0f;
    
    // Simulate export progress
    for (int i = 0; i <= 100; i += 10) {
        m_exportProgress = i / 100.0f;
        std::this_thread::sleep_for(std::chrono::milliseconds(100));
    }
    
    LOGI("Export completed");
    return true;
}

void VideoEngine::renderLoop() {
    LOGI("Starting render loop");
    
    auto lastFrameTime = std::chrono::high_resolution_clock::now();
    const auto frameDuration = std::chrono::microseconds(
        static_cast<int>(1000000.0f / m_frameRate));
    
    while (!m_shouldStopRender) {
        auto currentTime = std::chrono::high_resolution_clock::now();
        
        // Update playback time if playing
        if (m_isPlaying) {
            updatePlaybackTime();
        }
        
        // Render the current frame
        renderFrame();
        
        // Sleep to maintain frame rate
        auto nextFrameTime = lastFrameTime + frameDuration;
        if (currentTime < nextFrameTime) {
            std::this_thread::sleep_until(nextFrameTime);
        }
        lastFrameTime = nextFrameTime;
    }
    
    LOGI("Render loop stopped");
}

void VideoEngine::updatePlaybackTime() {
    // Advance time by one frame duration
    long frameDurationMs = static_cast<long>(1000.0f / m_frameRate);
    m_currentTimeMs += frameDurationMs;
    
    // TODO: Add proper timing and synchronization
}

std::shared_ptr<LayerData> VideoEngine::findLayer(long layerHandle) {
    auto it = std::find_if(m_layers.begin(), m_layers.end(),
                          [layerHandle](const std::shared_ptr<LayerData>& layer) {
                              return layer->handle == layerHandle;
                          });
    
    return (it != m_layers.end()) ? *it : nullptr;
}

void VideoEngine::sortLayersByZIndex() {
    std::sort(m_layers.begin(), m_layers.end(),
             [](const std::shared_ptr<LayerData>& a, const std::shared_ptr<LayerData>& b) {
                 return a->zIndex < b->zIndex;
             });
}