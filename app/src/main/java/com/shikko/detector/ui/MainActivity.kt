package com.shikko.detector.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.shikko.detector.data.ShikkoDatabase
import com.shikko.detector.data.ShikkoRepository
import com.shikko.detector.databinding.ActivityMainBinding
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val db by lazy { ShikkoDatabase.getInstance(this) }
    private val repo by lazy { ShikkoRepository(db.shikkoDao()) }
    private val factory by lazy { ShikkoViewModelFactory(repo) }
    private val vm: HistoryViewModel by viewModels { factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        observeStats()
    }

    private fun setupUI() {
        binding.btnStartSession.setOnClickListener {
            startActivity(Intent(this, DetectionActivity::class.java))
        }

        binding.btnViewHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
    }

    private fun observeStats() {
        vm.stats.observe(this) { stats ->
            binding.tvTotalSessions.text = stats.totalSessions.toString()
            binding.tvTotalCorrect.text  = stats.totalCorrectReps.toString()
            binding.tvAccuracy.text      = "%.0f%%".format(stats.overallAccuracy)
            val mins = stats.totalPracticeSeconds / 60
            binding.tvPracticeTime.text  = "${mins}m"
        }

        vm.sessions.observe(this) { sessions ->
            val recent = sessions.take(3)
            if (recent.isEmpty()) {
                binding.tvRecentLabel.text = "No sessions yet — start training!"
                binding.recentSessionsContainer.removeAllViews()
                return@observe
            }
            binding.tvRecentLabel.text = "Recent Sessions"
            // Recent sessions summary text
            val sb = StringBuilder()
            val sdf = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
            recent.forEach { s ->
                sb.append("• ${sdf.format(Date(s.timestamp))}  " +
                          "✓${s.correctReps}  ✗${s.incorrectReps}  " +
                          "Score: ${"%.0f".format(s.averageScore * 100)}%\n")
            }
            binding.tvRecentSessions.text = sb.toString().trimEnd()
        }
    }

    override fun onResume() {
        super.onResume()
        vm.loadStats()
    }
}
