#ifndef OPENGLRENDERER_H
#define OPENGLRENDERER_H

#include <jni.h>

/**
 * Minimal OpenGL renderer stub for video editing
 * This is a placeholder implementation to get the project building
 */
class OpenGLRenderer {
public:
    OpenGLRenderer();
    ~OpenGLRenderer();
    
    bool initialize(int width, int height);
    void destroy();
    
    void setSurface(JNIEnv* env, jobject surface);
    void renderFrame();
    
    // Basic rendering methods
    void clear();
    void drawLayer(int layerId, float x, float y, float scaleX, float scaleY, float rotation, float opacity);
    
    // Texture management
    int loadTexture(const char* path);
    void deleteTexture(int textureId);
    
    // Layer rendering
    void renderLayer(void* layer, long currentTime);
    
    // Frame presentation
    void present();
    
private:
    int m_width;
    int m_height;
    bool m_initialized;
    jobject m_surface;
    JNIEnv* m_env;
};

#endif // OPENGLRENDERER_H
