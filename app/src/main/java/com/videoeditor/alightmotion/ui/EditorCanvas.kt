package com.videoeditor.alightmotion.ui

import android.content.Context
import android.opengl.GLSurfaceView
import android.util.AttributeSet
import android.view.MotionEvent
import com.videoeditor.alightmotion.viewmodel.VideoEditorViewModel
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

/**
 * Custom GLSurfaceView for rendering the video composition
 */
class EditorCanvas @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : GLSurfaceView(context, attrs) {
    
    private var viewModel: VideoEditorViewModel? = null
    private val renderer = VideoRenderer()
    
    init {
        // Set OpenGL ES 3.0 context
        setEGLContextClientVersion(3)
        
        // Set the renderer
        setRenderer(renderer)
        
        // Render only when data changes
        renderMode = RENDERMODE_WHEN_DIRTY
    }
    
    /**
     * Set the ViewModel for communication with the native engine
     */
    fun setViewModel(viewModel: VideoEditorViewModel) {
        this.viewModel = viewModel
        renderer.setViewModel(viewModel)
        
        // Set this surface in the native engine
        viewModel.setSurface(holder.surface)
    }
    
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                // Handle touch down for layer selection/manipulation
                handleTouchDown(event.x, event.y)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                // Handle touch move for layer transformation
                handleTouchMove(event.x, event.y)
                return true
            }
            MotionEvent.ACTION_UP -> {
                // Handle touch up
                handleTouchUp(event.x, event.y)
                return true
            }
        }
        return super.onTouchEvent(event)
    }
    
    private fun handleTouchDown(x: Float, y: Float) {
        // TODO: Implement layer selection logic
        // This would involve:
        // 1. Converting screen coordinates to world coordinates
        // 2. Hit testing against active layers
        // 3. Selecting the topmost layer at the touch point
    }
    
    private fun handleTouchMove(x: Float, y: Float) {
        // TODO: Implement layer transformation logic
        // This would involve:
        // 1. Calculating transform delta from previous touch position
        // 2. Applying transformation to selected layer
        // 3. Updating the layer properties via ViewModel
    }
    
    private fun handleTouchUp(x: Float, y: Float) {
        // TODO: Implement touch up logic
        // This would involve:
        // 1. Finalizing any ongoing transformations
        // 2. Deselecting layers if appropriate
    }
    
    /**
     * Request a frame render
     */
    override fun requestRender() {
        super.requestRender()
    }
    
    /**
     * Custom OpenGL renderer for video composition
     */
    private class VideoRenderer : GLSurfaceView.Renderer {
        
        private var viewModel: VideoEditorViewModel? = null
        private var surfaceWidth = 0
        private var surfaceHeight = 0
        
        fun setViewModel(viewModel: VideoEditorViewModel) {
            this.viewModel = viewModel
        }
        
        override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
            // OpenGL context is created
            // The actual OpenGL setup is handled in the native code
        }
        
        override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
            surfaceWidth = width
            surfaceHeight = height
            
            // Update viewport in native code
            // The native engine will handle the actual OpenGL viewport setup
        }
        
        override fun onDrawFrame(gl: GL10?) {
            // Render the current frame
            // The actual rendering is done in the native VideoEngine
            viewModel?.let { vm ->
                // The native engine handles the rendering through JNI
                // This just triggers the render call
            }
        }
    }
}