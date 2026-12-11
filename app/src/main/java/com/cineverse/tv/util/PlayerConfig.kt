package com.cineverse.tv.util

object PlayerConfig {
    /**
     * TMDB provides metadata only, not video streams, so every title plays this
     * reference MP4 (required by the assessment brief).
     */
    const val SAMPLE_VIDEO_URL = "https://samplelib.com/mp4/sample-30s.mp4"
}
