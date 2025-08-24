#include "OpenGLRenderer.h"
#include <android/log.h>

#define LOG_TAG "OpenGLRenderer"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

OpenGLRenderer::OpenGLRenderer()
    : m_width(0)
    , m_height(0)
    , m_initialized(false)
    , m_surface(nullptr)
    , m_env(nullptr) {
    LOGI("OpenGLRenderer constructor");
}

OpenGLRenderer::~OpenGLRenderer() {
    LOGI("OpenGLRenderer destructor");
    destroy();
}

bool OpenGLRenderer::initialize(int width, int height) {
    LOGI("Initializing OpenGL renderer: %dx%d", width, height);
    
    m_width = width;
    m_height = height;
    m_initialized = true;
    
    LOGI("OpenGL renderer initialized (stub implementation)");
    return true;
}

void OpenGLRenderer::destroy() {
    LOGI("Destroying OpenGL renderer");
    
    if (m_surface && m_env) {
        m_env->DeleteGlobalRef(m_surface);
        m_surface = nullptr;
    }
    
    m_initialized = false;
    LOGI("OpenGL renderer destroyed");
}

void OpenGLRenderer::setSurface(JNIEnv* env, jobject surface) {
    LOGI("Setting surface for OpenGL renderer");
    
    if (m_surface && m_env) {
        m_env->DeleteGlobalRef(m_surface);
    }
    
    m_env = env;
    if (surface) {
        m_surface = env->NewGlobalRef(surface);
    } else {
        m_surface = nullptr;
    }
}

void OpenGLRenderer::renderFrame() {
    if (!m_initialized) {
        return;
    }
    
    // Stub implementation - just log that rendering would happen
    static int frameCount = 0;
    if (frameCount % 30 == 0) { // Log every 30 frames to avoid spam
        LOGI("Rendering frame %d", frameCount);
    }
    frameCount++;
}

void OpenGLRenderer::clear() {
    if (!m_initialized) {
        return;
    }
    
    LOGI("Clearing OpenGL renderer");
}

void OpenGLRenderer::drawLayer(int layerId, float x, float y, float scaleX, float scaleY, float rotation, float opacity) {
    if (!m_initialized) {
        return;
    }
    
    // Stub implementation - just log the draw call
    LOGI("Drawing layer %d at (%.2f, %.2f) scale(%.2f, %.2f) rotation %.2f opacity %.2f", 
         layerId, x, y, scaleX, scaleY, rotation, opacity);
}

int OpenGLRenderer::loadTexture(const char* path) {
    if (!m_initialized) {
        return -1;
    }
    
    // Stub implementation - return a dummy texture ID
    static int nextTextureId = 1;
    LOGI("Loading texture from path: %s, assigned ID: %d", path, nextTextureId);
    return nextTextureId++;
}

void OpenGLRenderer::deleteTexture(int textureId) {
    if (!m_initialized) {
        return;
    }
    
    LOGI("Deleting texture with ID: %d", textureId);
}

void OpenGLRenderer::renderLayer(void* layer, long currentTime) {
    if (!m_initialized) {
        return;
    }
    
    // Stub implementation - just log the render call
    LOGI("Rendering layer at time: %ld ms", currentTime);
}

void OpenGLRenderer::present() {
    if (!m_initialized) {
        return;
    }
    
    // Stub implementation - just log the present call
    LOGI("Presenting frame");
}
