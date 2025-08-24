#ifndef VIDEOENGINE_H
#define VIDEOENGINE_H

#include <jni.h>
#include <string>
#include <vector>
#include <memory>
#include <thread>
#include <mutex>
#include <atomic>

// Forward declarations
class OpenGLRenderer;
class FFmpegDecoder;
struct LayerData;

/**
 * Main video editing engine that manages the composition and rendering
 */
class VideoEngine {
public:
    VideoEngine();
    ~VideoEngine();
    
    // Engine lifecycle
    bool initialize(int width, int height, float frameRate);
    void destroy();
    
    // Media loading
    bool loadVideo(const char* videoPath);
    
    // Layer management
    long addLayer(const char* layerId, int layerType, const char* contentPath, 
                  long startTimeMs, long durationMs);
    void removeLayer(long layerHandle);
    void updateLayerTransform(long layerHandle, float x, float y, 
                            float scaleX, float scaleY, float rotation, float opacity);
    
    // Playback control
    void play();
    void pause();
    void seekTo(long timeMs);
    bool isPlaying() const { return m_isPlaying; }
    long getCurrentTime() const { return m_currentTimeMs; }
    
    // Effects and filters
    void setFilter(long layerHandle, int filterType, float intensity);
    
    // Rendering
    void setSurface(JNIEnv* env, jobject surface);
    void renderFrame();
    
    // Export
    bool exportProject(const char* outputPath, int width, int height, 
                      float frameRate, int bitrate);
    float getExportProgress() const { return m_exportProgress; }
    
private:
    // Engine state
    int m_width;
    int m_height;
    float m_frameRate;
    std::atomic<bool> m_isPlaying;
    std::atomic<long> m_currentTimeMs;
    std::atomic<float> m_exportProgress;
    
    // Components
    std::unique_ptr<OpenGLRenderer> m_renderer;
    std::unique_ptr<FFmpegDecoder> m_decoder;
    
    // Layer management
    std::vector<std::shared_ptr<LayerData>> m_layers;
    std::mutex m_layersMutex;
    long m_nextLayerHandle;
    
    // Threading
    std::thread m_renderThread;
    std::atomic<bool> m_shouldStopRender;
    
    // Helper methods
    void renderLoop();
    void updatePlaybackTime();
    std::shared_ptr<LayerData> findLayer(long layerHandle);
    void sortLayersByZIndex();
};

/**
 * Layer data structure for internal use
 */
struct LayerData {
    long handle;
    std::string id;
    int type;           // 0=video, 1=image, 2=text, 3=shape
    std::string contentPath;
    long startTimeMs;
    long durationMs;
    int zIndex;
    
    // Transform properties
    float x, y;
    float scaleX, scaleY;
    float rotation;
    float opacity;
    
    // Filter properties
    int filterType;     // 0=none, 1=brightness, 2=contrast, etc.
    float filterIntensity;
    
    // OpenGL resources
    unsigned int textureId;
    bool isTextureLoaded;
    
    LayerData(long h, const std::string& i, int t, const std::string& path, 
              long start, long duration)
        : handle(h), id(i), type(t), contentPath(path), 
          startTimeMs(start), durationMs(duration), zIndex(0),
          x(0), y(0), scaleX(1), scaleY(1), rotation(0), opacity(1),
          filterType(0), filterIntensity(0),
          textureId(0), isTextureLoaded(false) {}
};

#endif // VIDEOENGINE_H