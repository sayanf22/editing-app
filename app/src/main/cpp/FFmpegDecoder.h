#ifndef FFMPEGDECODER_H
#define FFMPEGDECODER_H

#include <cstdint>

// Forward declarations for FFmpeg structures
struct AVFormatContext;
struct AVCodecContext;
struct SwsContext;
struct AVFrame;

/**
 * FFmpeg-based video decoder for loading and decoding video files
 */
class FFmpegDecoder {
public:
    FFmpegDecoder();
    ~FFmpegDecoder();
    
    // Initialization
    bool initialize();
    
    // Video loading and control
    bool loadVideo(const char* videoPath);
    bool seekTo(long timeMs);
    bool decodeFrame(uint8_t** frameData, int* width, int* height);
    
    // Video properties
    int getWidth() const;
    int getHeight() const;
    long getDuration() const;
    
private:
    // FFmpeg contexts
    AVFormatContext* m_formatContext;
    AVCodecContext* m_codecContext;
    SwsContext* m_swsContext;
    
    // Frame buffers
    AVFrame* m_frame;       // Original frame
    AVFrame* m_frameRGB;    // RGB converted frame
    uint8_t* m_buffer;      // RGB buffer
    
    // Video properties
    int m_videoStreamIndex;
    int m_width;
    int m_height;
    
    // Helper methods
    void cleanup();
};

#endif // FFMPEGDECODER_H