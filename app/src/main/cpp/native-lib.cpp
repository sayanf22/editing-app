#include <jni.h>
#include <string>
#include <android/log.h>
#include "VideoEngine.h"

#define LOG_TAG "VideoEditor"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

// Global reference to the VideoEngine instance
static VideoEngine* g_videoEngine = nullptr;

extern "C" {

/**
 * Initialize the video engine
 */
JNIEXPORT jlong JNICALL
Java_com_videoeditor_alightmotion_engine_VideoEngineJNI_initEngine(
        JNIEnv *env,
        jobject thiz,
        jint width,
        jint height,
        jfloat frameRate) {
    
    LOGI("Initializing VideoEngine with dimensions: %dx%d @ %.2f fps", width, height, frameRate);
    
    if (g_videoEngine != nullptr) {
        delete g_videoEngine;
    }
    
    g_videoEngine = new VideoEngine();
    bool success = g_videoEngine->initialize(width, height, frameRate);
    
    if (!success) {
        LOGE("Failed to initialize VideoEngine");
        delete g_videoEngine;
        g_videoEngine = nullptr;
        return 0;
    }
    
    return reinterpret_cast<jlong>(g_videoEngine);
}

/**
 * Destroy the video engine
 */
JNIEXPORT void JNICALL
Java_com_videoeditor_alightmotion_engine_VideoEngineJNI_destroyEngine(
        JNIEnv *env,
        jobject thiz,
        jlong enginePtr) {
    
    VideoEngine* engine = reinterpret_cast<VideoEngine*>(enginePtr);
    if (engine != nullptr) {
        LOGI("Destroying VideoEngine");
        delete engine;
        if (engine == g_videoEngine) {
            g_videoEngine = nullptr;
        }
    }
}

/**
 * Load a video file
 */
JNIEXPORT jboolean JNICALL
Java_com_videoeditor_alightmotion_engine_VideoEngineJNI_loadVideo(
        JNIEnv *env,
        jobject thiz,
        jlong enginePtr,
        jstring videoPath) {
    
    VideoEngine* engine = reinterpret_cast<VideoEngine*>(enginePtr);
    if (engine == nullptr) {
        LOGE("VideoEngine is null");
        return JNI_FALSE;
    }
    
    const char* path = env->GetStringUTFChars(videoPath, 0);
    bool success = engine->loadVideo(path);
    env->ReleaseStringUTFChars(videoPath, path);
    
    LOGI("Load video result: %s", success ? "success" : "failed");
    return success ? JNI_TRUE : JNI_FALSE;
}

/**
 * Add a layer to the composition
 */
JNIEXPORT jlong JNICALL
Java_com_videoeditor_alightmotion_engine_VideoEngineJNI_addLayer(
        JNIEnv *env,
        jobject thiz,
        jlong enginePtr,
        jstring layerId,
        jint layerType,
        jstring contentPath,
        jlong startTimeMs,
        jlong durationMs) {
    
    VideoEngine* engine = reinterpret_cast<VideoEngine*>(enginePtr);
    if (engine == nullptr) {
        LOGE("VideoEngine is null");
        return 0;
    }
    
    const char* id = env->GetStringUTFChars(layerId, 0);
    const char* path = contentPath ? env->GetStringUTFChars(contentPath, 0) : nullptr;
    
    long layerHandle = engine->addLayer(id, layerType, path, startTimeMs, durationMs);
    
    env->ReleaseStringUTFChars(layerId, id);
    if (path) {
        env->ReleaseStringUTFChars(contentPath, path);
    }
    
    LOGI("Added layer with handle: %ld", layerHandle);
    return layerHandle;
}

/**
 * Seek to a specific time position
 */
JNIEXPORT void JNICALL
Java_com_videoeditor_alightmotion_engine_VideoEngineJNI_seekTo(
        JNIEnv *env,
        jobject thiz,
        jlong enginePtr,
        jlong timeMs) {
    
    VideoEngine* engine = reinterpret_cast<VideoEngine*>(enginePtr);
    if (engine != nullptr) {
        engine->seekTo(timeMs);
        LOGI("Seeked to time: %ld ms", timeMs);
    }
}

/**
 * Start playback
 */
JNIEXPORT void JNICALL
Java_com_videoeditor_alightmotion_engine_VideoEngineJNI_play(
        JNIEnv *env,
        jobject thiz,
        jlong enginePtr) {
    
    VideoEngine* engine = reinterpret_cast<VideoEngine*>(enginePtr);
    if (engine != nullptr) {
        engine->play();
        LOGI("Started playback");
    }
}

/**
 * Pause playback
 */
JNIEXPORT void JNICALL
Java_com_videoeditor_alightmotion_engine_VideoEngineJNI_pause(
        JNIEnv *env,
        jobject thiz,
        jlong enginePtr) {
    
    VideoEngine* engine = reinterpret_cast<VideoEngine*>(enginePtr);
    if (engine != nullptr) {
        engine->pause();
        LOGI("Paused playback");
    }
}

/**
 * Apply a color filter to a layer
 */
JNIEXPORT void JNICALL
Java_com_videoeditor_alightmotion_engine_VideoEngineJNI_setFilter(
        JNIEnv *env,
        jobject thiz,
        jlong enginePtr,
        jlong layerHandle,
        jint filterType,
        jfloat intensity) {
    
    VideoEngine* engine = reinterpret_cast<VideoEngine*>(enginePtr);
    if (engine != nullptr) {
        engine->setFilter(layerHandle, filterType, intensity);
        LOGI("Applied filter type %d with intensity %.2f to layer %ld", 
             filterType, intensity, layerHandle);
    }
}

/**
 * Update layer transform properties
 */
JNIEXPORT void JNICALL
Java_com_videoeditor_alightmotion_engine_VideoEngineJNI_updateLayerTransform(
        JNIEnv *env,
        jobject thiz,
        jlong enginePtr,
        jlong layerHandle,
        jfloat x, jfloat y,
        jfloat scaleX, jfloat scaleY,
        jfloat rotation,
        jfloat opacity) {
    
    VideoEngine* engine = reinterpret_cast<VideoEngine*>(enginePtr);
    if (engine != nullptr) {
        engine->updateLayerTransform(layerHandle, x, y, scaleX, scaleY, rotation, opacity);
    }
}

/**
 * Start export process
 */
JNIEXPORT jboolean JNICALL
Java_com_videoeditor_alightmotion_engine_VideoEngineJNI_exportProject(
        JNIEnv *env,
        jobject thiz,
        jlong enginePtr,
        jstring outputPath,
        jint width,
        jint height,
        jfloat frameRate,
        jint bitrate) {
    
    VideoEngine* engine = reinterpret_cast<VideoEngine*>(enginePtr);
    if (engine == nullptr) {
        LOGE("VideoEngine is null");
        return JNI_FALSE;
    }
    
    const char* path = env->GetStringUTFChars(outputPath, 0);
    bool success = engine->exportProject(path, width, height, frameRate, bitrate);
    env->ReleaseStringUTFChars(outputPath, path);
    
    LOGI("Export project result: %s", success ? "success" : "failed");
    return success ? JNI_TRUE : JNI_FALSE;
}

/**
 * Get export progress (0.0 to 1.0)
 */
JNIEXPORT jfloat JNICALL
Java_com_videoeditor_alightmotion_engine_VideoEngineJNI_getExportProgress(
        JNIEnv *env,
        jobject thiz,
        jlong enginePtr) {
    
    VideoEngine* engine = reinterpret_cast<VideoEngine*>(enginePtr);
    if (engine != nullptr) {
        return engine->getExportProgress();
    }
    return 0.0f;
}

/**
 * Set the render surface for OpenGL rendering
 */
JNIEXPORT void JNICALL
Java_com_videoeditor_alightmotion_engine_VideoEngineJNI_setSurface(
        JNIEnv *env,
        jobject thiz,
        jlong enginePtr,
        jobject surface) {
    
    VideoEngine* engine = reinterpret_cast<VideoEngine*>(enginePtr);
    if (engine != nullptr) {
        engine->setSurface(env, surface);
        LOGI("Set render surface");
    }
}

/**
 * Render the current frame
 */
JNIEXPORT void JNICALL
Java_com_videoeditor_alightmotion_engine_VideoEngineJNI_renderFrame(
        JNIEnv *env,
        jobject thiz,
        jlong enginePtr) {
    
    VideoEngine* engine = reinterpret_cast<VideoEngine*>(enginePtr);
    if (engine != nullptr) {
        engine->renderFrame();
    }
}

} // extern "C"