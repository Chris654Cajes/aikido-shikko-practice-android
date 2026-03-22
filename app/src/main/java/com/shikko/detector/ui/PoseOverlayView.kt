package com.shikko.detector.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PointF
import android.util.AttributeSet
import android.view.View
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseLandmark

class PoseOverlayView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private var pose: Pose? = null
    private var imageWidth: Int = 1
    private var imageHeight: Int = 1
    private var isFrontCamera: Boolean = true
    private var isCorrect: Boolean = false
    private var score: Float = 0f

    private val jointPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val bonePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 5f
        strokeCap = Paint.Cap.ROUND
    }

    private val scoreBackgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val scoreTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 42f
        textAlign = Paint.Align.CENTER
        color = Color.WHITE
    }

    // Indigo blue: #3F51B5, correct green tint, incorrect red tint
    private val INDIGO    = Color.parseColor("#3F51B5")
    private val CORRECT   = Color.parseColor("#4CAF50")
    private val INCORRECT = Color.parseColor("#F44336")
    private val WHITE     = Color.WHITE

    fun updatePose(pose: Pose, width: Int, height: Int, front: Boolean, correct: Boolean, s: Float) {
        this.pose = pose
        this.imageWidth = width
        this.imageHeight = height
        this.isFrontCamera = front
        this.isCorrect = correct
        this.score = s
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val p = pose ?: return
        val color = if (isCorrect) CORRECT else INCORRECT

        bonePaint.color = color
        jointPaint.color = color

        // Draw skeleton connections
        drawBone(canvas, p, PoseLandmark.LEFT_SHOULDER, PoseLandmark.RIGHT_SHOULDER)
        drawBone(canvas, p, PoseLandmark.LEFT_SHOULDER, PoseLandmark.LEFT_ELBOW)
        drawBone(canvas, p, PoseLandmark.LEFT_ELBOW, PoseLandmark.LEFT_WRIST)
        drawBone(canvas, p, PoseLandmark.RIGHT_SHOULDER, PoseLandmark.RIGHT_ELBOW)
        drawBone(canvas, p, PoseLandmark.RIGHT_ELBOW, PoseLandmark.RIGHT_WRIST)
        drawBone(canvas, p, PoseLandmark.LEFT_SHOULDER, PoseLandmark.LEFT_HIP)
        drawBone(canvas, p, PoseLandmark.RIGHT_SHOULDER, PoseLandmark.RIGHT_HIP)
        drawBone(canvas, p, PoseLandmark.LEFT_HIP, PoseLandmark.RIGHT_HIP)
        drawBone(canvas, p, PoseLandmark.LEFT_HIP, PoseLandmark.LEFT_KNEE)
        drawBone(canvas, p, PoseLandmark.LEFT_KNEE, PoseLandmark.LEFT_ANKLE)
        drawBone(canvas, p, PoseLandmark.RIGHT_HIP, PoseLandmark.RIGHT_KNEE)
        drawBone(canvas, p, PoseLandmark.RIGHT_KNEE, PoseLandmark.RIGHT_ANKLE)
        drawBone(canvas, p, PoseLandmark.LEFT_ANKLE, PoseLandmark.LEFT_FOOT_INDEX)
        drawBone(canvas, p, PoseLandmark.RIGHT_ANKLE, PoseLandmark.RIGHT_FOOT_INDEX)

        // Draw joints
        p.allPoseLandmarks.forEach { lm ->
            if (lm.inFrameLikelihood > 0.5f) {
                val pt = translatePoint(lm.position)
                canvas.drawCircle(pt.x, pt.y, 10f, jointPaint)
                // White centre dot
                jointPaint.color = WHITE
                canvas.drawCircle(pt.x, pt.y, 4f, jointPaint)
                jointPaint.color = color
            }
        }

        // Score pill
        val scorePercent = (score * 100).toInt()
        val pillW = 160f; val pillH = 60f
        val cx = width - pillW / 2 - 16f; val cy = pillH / 2 + 16f
        scoreBackgroundPaint.color = Color.argb(180, 0, 0, 0)
        canvas.drawRoundRect(cx - pillW/2, cy - pillH/2, cx + pillW/2, cy + pillH/2, 30f, 30f, scoreBackgroundPaint)
        scoreTextPaint.color = color
        canvas.drawText("$scorePercent%", cx, cy + 14f, scoreTextPaint)
    }

    private fun drawBone(canvas: Canvas, pose: Pose, start: Int, end: Int) {
        val a = pose.getPoseLandmark(start) ?: return
        val b = pose.getPoseLandmark(end) ?: return
        if (a.inFrameLikelihood < 0.5f || b.inFrameLikelihood < 0.5f) return
        val ptA = translatePoint(a.position)
        val ptB = translatePoint(b.position)
        canvas.drawLine(ptA.x, ptA.y, ptB.x, ptB.y, bonePaint)
    }

    private fun translatePoint(pos: PointF): PointF {
        val x = if (isFrontCamera) (1f - pos.x / imageWidth) * width
                else (pos.x / imageWidth) * width
        val y = (pos.y / imageHeight) * height
        return PointF(x, y)
    }
}
