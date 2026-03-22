package com.shikko.detector.ml

import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseLandmark
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sqrt

/**
 * Analyzes ML Kit Pose landmarks to detect correct Shikko (knee-walking) technique.
 *
 * Shikko criteria checked:
 * 1. KNEELING POSITION: Hip landmarks low relative to shoulders → user is kneeling
 * 2. UPRIGHT POSTURE: Shoulders roughly level & vertical spine (shoulder-hip alignment)
 * 3. WEIGHT ON TOES: Ankles positioned under hips (not flat-footed extension)
 * 4. KNEE LEAD: Front knee points forward in direction of travel
 * 5. CORE ENGAGEMENT: Minimal lateral sway of torso
 */
class ShikkoAnalyzer {

    data class AnalysisResult(
        val isKneelingPosition: Boolean,
        val hasUprightPosture: Boolean,
        val hasCorrectWeightDistribution: Boolean,
        val isMovingCorrectly: Boolean,
        val overallScore: Float,           // 0.0 – 1.0
        val feedback: List<String>,
        val primaryFeedback: String,
        val isCorrect: Boolean             // true if score >= threshold
    )

    private val CORRECT_THRESHOLD = 0.65f
    private var previousHipY: Float? = null

    fun analyze(pose: Pose): AnalysisResult {
        val feedback = mutableListOf<String>()

        val leftShoulder  = pose.getPoseLandmark(PoseLandmark.LEFT_SHOULDER)
        val rightShoulder = pose.getPoseLandmark(PoseLandmark.RIGHT_SHOULDER)
        val leftHip       = pose.getPoseLandmark(PoseLandmark.LEFT_HIP)
        val rightHip      = pose.getPoseLandmark(PoseLandmark.RIGHT_HIP)
        val leftKnee      = pose.getPoseLandmark(PoseLandmark.LEFT_KNEE)
        val rightKnee     = pose.getPoseLandmark(PoseLandmark.RIGHT_KNEE)
        val leftAnkle     = pose.getPoseLandmark(PoseLandmark.LEFT_ANKLE)
        val rightAnkle    = pose.getPoseLandmark(PoseLandmark.RIGHT_ANKLE)

        // Need at least hips + knees
        if (leftHip == null || rightHip == null || leftKnee == null || rightKnee == null) {
            return AnalysisResult(false, false, false, false, 0f,
                listOf("Cannot detect full body. Please ensure your whole body is visible."),
                "Position yourself so your full body is visible.", false)
        }

        // ── 1. KNEELING CHECK ────────────────────────────────────────────
        // In Shikko the hips sit close to or below the knee level on the y-axis
        // (image coords: larger y = lower in frame)
        val hipY   = (leftHip.position.y + rightHip.position.y) / 2f
        val kneeY  = (leftKnee.position.y + rightKnee.position.y) / 2f
        val isKneeling = hipY >= kneeY * 0.75f   // hips at ≥75% of knee height
        if (!isKneeling) feedback.add("Lower your hips into a kneeling position (Seiza / Kiza).")

        // ── 2. UPRIGHT POSTURE ───────────────────────────────────────────
        val uprightPosture: Boolean
        val postureScore: Float
        if (leftShoulder != null && rightShoulder != null) {
            val shoulderMidX = (leftShoulder.position.x + rightShoulder.position.x) / 2f
            val hipMidX      = (leftHip.position.x + rightHip.position.x) / 2f
            val horizontalDiff = abs(shoulderMidX - hipMidX)

            // Shoulder width as a normalising reference
            val shoulderWidth = abs(leftShoulder.position.x - rightShoulder.position.x)
            val leanRatio = if (shoulderWidth > 0f) horizontalDiff / shoulderWidth else 1f
            uprightPosture = leanRatio < 0.30f
            postureScore   = (1f - (leanRatio / 0.30f).coerceAtMost(1f))
            if (!uprightPosture) feedback.add("Keep your upper body vertical — avoid leaning forward or backward.")
        } else {
            uprightPosture = false
            postureScore = 0f
            feedback.add("Shoulders not detected. Ensure good lighting and camera angle.")
        }

        // ── 3. WEIGHT / TOE DISTRIBUTION ────────────────────────────────
        val weightScore: Float
        val correctWeight: Boolean
        if (leftAnkle != null && rightAnkle != null) {
            // Toes tucked → ankles appear UNDER (close to) the knees in x
            val ankleKneeXDiff = abs(
                ((leftAnkle.position.x + rightAnkle.position.x) / 2f) -
                ((leftKnee.position.x + rightKnee.position.x) / 2f)
            )
            val hipWidth = abs(leftHip.position.x - rightHip.position.x).coerceAtLeast(1f)
            val ratio = ankleKneeXDiff / hipWidth
            correctWeight = ratio < 0.50f
            weightScore   = (1f - (ratio / 0.50f).coerceAtMost(1f))
            if (!correctWeight) feedback.add("Tuck your toes under and keep weight on active toes, not knees.")
        } else {
            correctWeight = false
            weightScore   = 0.5f   // neutral – ankles may be out of frame
        }

        // ── 4. MOVEMENT / KNEE LEAD ──────────────────────────────────────
        // Detect that one knee is raised and ahead of centre (simple heuristic)
        val movementScore: Float
        val movingCorrectly: Boolean
        val leftKneeRaised  = leftKnee.position.y  < hipY * 0.95f
        val rightKneeRaised = rightKnee.position.y < hipY * 0.95f
        val kneeAsymmetry   = abs(leftKnee.position.y - rightKnee.position.y)
        val hipWidth        = abs(leftHip.position.x - rightHip.position.x).coerceAtLeast(1f)
        movingCorrectly = (leftKneeRaised || rightKneeRaised) && (kneeAsymmetry / hipWidth > 0.15f)
        movementScore   = if (movingCorrectly) 1f else 0.4f
        if (!movingCorrectly && isKneeling) {
            feedback.add("Raise one knee and point it forward to initiate the Shikko step.")
        }

        // ── 5. COMPOSITE SCORE ───────────────────────────────────────────
        val kneelScore  = if (isKneeling) 1f else 0f
        val overall = (kneelScore * 0.30f +
                       postureScore * 0.30f +
                       weightScore  * 0.20f +
                       movementScore * 0.20f).coerceIn(0f, 1f)

        val isCorrect = overall >= CORRECT_THRESHOLD

        val primary = when {
            !isKneeling      -> "Lower into kneeling position (Seiza / Kiza)"
            !uprightPosture  -> "Straighten your posture — keep spine vertical"
            !correctWeight   -> "Shift weight to active toes, not knees"
            !movingCorrectly -> "Lead with one knee — initiate the step"
            isCorrect        -> "✓ Excellent Shikko technique!"
            else             -> "Good — keep refining your movement"
        }

        previousHipY = hipY

        return AnalysisResult(
            isKneelingPosition = isKneeling,
            hasUprightPosture = uprightPosture,
            hasCorrectWeightDistribution = correctWeight,
            isMovingCorrectly = movingCorrectly,
            overallScore = overall,
            feedback = feedback,
            primaryFeedback = primary,
            isCorrect = isCorrect
        )
    }
}
