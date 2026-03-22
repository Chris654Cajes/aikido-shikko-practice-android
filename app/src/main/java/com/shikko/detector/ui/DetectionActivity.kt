package com.shikko.detector.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.accurate.AccuratePoseDetectorOptions
import com.shikko.detector.data.ShikkoDatabase
import com.shikko.detector.data.ShikkoRepository
import com.shikko.detector.databinding.ActivityDetectionBinding
import com.shikko.detector.ml.ShikkoAnalyzer
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class DetectionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetectionBinding
    private lateinit var cameraExecutor: ExecutorService

    private val db by lazy { ShikkoDatabase.getInstance(this) }
    private val repo by lazy { ShikkoRepository(db.shikkoDao()) }
    private val factory by lazy { ShikkoViewModelFactory(repo) }
    private val vm: DetectionViewModel by viewModels { factory }

    private val analyzer = ShikkoAnalyzer()
    private val poseDetector by lazy {
        PoseDetection.getClient(
            AccuratePoseDetectorOptions.Builder()
                .setDetectorMode(AccuratePoseDetectorOptions.STREAM_MODE)
                .build()
        )
    }

    private val requestPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) startCamera() else finish()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        cameraExecutor = Executors.newSingleThreadExecutor()
        setupUI()
        observeViewModel()

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED) {
            startCamera()
        } else {
            requestPermission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun setupUI() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnStartStop.setOnClickListener {
            if (vm.isSessionActive.value == true) {
                vm.stopSession()
                binding.btnStartStop.text = "START SESSION"
            } else {
                vm.startSession()
                binding.btnStartStop.text = "STOP SESSION"
            }
        }
    }

    private fun observeViewModel() {
        vm.correctReps.observe(this) { binding.tvCorrectReps.text = it.toString() }
        vm.incorrectReps.observe(this) { binding.tvIncorrectReps.text = it.toString() }

        vm.elapsedSeconds.observe(this) { secs ->
            val m = secs / 60; val s = secs % 60
            binding.tvTimer.text = "%02d:%02d".format(m, s)
        }

        vm.latestResult.observe(this) { result ->
            result ?: return@observe
            binding.tvFeedback.text = result.primaryFeedback

            val statusColor = if (result.isCorrect)
                getColor(android.R.color.holo_green_light)
            else
                getColor(android.R.color.holo_red_light)
            binding.tvFeedback.setTextColor(statusColor)

            val score = (result.overallScore * 100).toInt()
            binding.progressScore.progress = score
            binding.tvScore.text = "$score%"

            // Criteria indicators
            binding.indicatorKneeling.isActivated   = result.isKneelingPosition
            binding.indicatorPosture.isActivated    = result.hasUprightPosture
            binding.indicatorWeight.isActivated     = result.hasCorrectWeightDistribution
            binding.indicatorMovement.isActivated   = result.isMovingCorrectly
        }

        vm.isSessionActive.observe(this) { active ->
            binding.sessionActiveIndicator.visibility = if (active) View.VISIBLE else View.GONE
        }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(binding.cameraPreview.surfaceProvider)
            }

            val imageAnalysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()

            imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->
                processImage(imageProxy)
            }

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    this,
                    CameraSelector.DEFAULT_FRONT_CAMERA,
                    preview,
                    imageAnalysis
                )
            } catch (e: Exception) {
                Log.e("DetectionActivity", "Camera bind failed", e)
            }
        }, ContextCompat.getMainExecutor(this))
    }

    @androidx.annotation.OptIn(ExperimentalGetImage::class)
    private fun processImage(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image ?: run { imageProxy.close(); return }
        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

        poseDetector.process(image)
            .addOnSuccessListener { pose ->
                if (pose.allPoseLandmarks.isNotEmpty()) {
                    val result = analyzer.analyze(pose)
                    vm.onAnalysisResult(result)
                    runOnUiThread {
                        binding.poseOverlay.updatePose(
                            pose,
                            imageProxy.width,
                            imageProxy.height,
                            true,
                            result.isCorrect,
                            result.overallScore
                        )
                    }
                }
            }
            .addOnFailureListener { Log.e("DetectionActivity", "Pose detection failed", it) }
            .addOnCompleteListener { imageProxy.close() }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (vm.isSessionActive.value == true) vm.stopSession()
        cameraExecutor.shutdown()
        poseDetector.close()
    }
}
