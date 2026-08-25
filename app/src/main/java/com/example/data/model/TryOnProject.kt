package com.example.data.model

enum class TryOnStatus {
    IDLE,
    VALIDATING_INPUT,
    DETECTING_BODY_POSE,
    ANALYZING_GARMENTS,
    SYNTHESIZING_TRY_ON,
    RENDERING_3D_PERSPECTIVES,
    COMPLETED,
    FAILED
}

enum class ThreeDAngle(
    val title: String,
    val degrees: Int,
    val description: String
) {
    FRONT("Front View", 0, "Direct front perspective"),
    FRONT_RIGHT("3/4 Right", 45, "Three-quarter right side angle"),
    RIGHT_PROFILE("Right Side", 90, "Complete right profile"),
    BACK("Back View", 180, "Full rear outfit drape and fit"),
    LEFT_PROFILE("Left Side", 270, "Complete left profile"),
    FRONT_LEFT("3/4 Left", 315, "Three-quarter left side angle");

    companion object {
        fun fromDegrees(angle: Float): ThreeDAngle {
            val norm = ((angle % 360) + 360) % 360
            return when {
                norm >= 337.5 || norm < 22.5 -> FRONT
                norm >= 22.5 && norm < 67.5 -> FRONT_RIGHT
                norm >= 67.5 && norm < 135 -> RIGHT_PROFILE
                norm >= 135 && norm < 225 -> BACK
                norm >= 225 && norm < 292.5 -> LEFT_PROFILE
                else -> FRONT_LEFT
            }
        }
    }
}

data class TryOnResult(
    val id: String,
    val timestamp: Long = System.currentTimeMillis(),
    val personImageBase64: String,
    val resultImageBase64: String,
    val clothingItems: List<ClothingItem>,
    val angleImagesBase64: Map<String, String> = emptyMap(),
    val fitAnalysis: String = "Seamless natural fabric drape and accurate lighting alignment.",
    val qualityScore: Int = 98,
    val isSaved: Boolean = true
)
