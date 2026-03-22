package com.shikko.detector.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.shikko.detector.R
import com.shikko.detector.data.ShikkoDatabase
import com.shikko.detector.data.ShikkoRepository
import com.shikko.detector.data.ShikkoSession
import com.shikko.detector.databinding.ActivityHistoryBinding
import java.text.SimpleDateFormat
import java.util.*

class HistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHistoryBinding
    private val db by lazy { ShikkoDatabase.getInstance(this) }
    private val repo by lazy { ShikkoRepository(db.shikkoDao()) }
    private val factory by lazy { ShikkoViewModelFactory(repo) }
    private val vm: HistoryViewModel by viewModels { factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        val adapter = SessionAdapter { id -> vm.deleteSession(id) }
        binding.recyclerSessions.layoutManager = LinearLayoutManager(this)
        binding.recyclerSessions.adapter = adapter

        vm.sessions.observe(this) { sessions ->
            adapter.submitList(sessions)
            binding.tvEmpty.visibility = if (sessions.isEmpty()) View.VISIBLE else View.GONE
        }

        vm.stats.observe(this) { stats ->
            binding.tvStatSessions.text    = stats.totalSessions.toString()
            binding.tvStatCorrect.text     = stats.totalCorrectReps.toString()
            binding.tvStatAccuracy.text    = "%.0f%%".format(stats.overallAccuracy)
            binding.tvStatAvgScore.text    = "%.0f%%".format(stats.averageScore * 100)
            val mins = stats.totalPracticeSeconds / 60
            binding.tvStatTime.text        = "${mins}m"
        }
    }
}

class SessionAdapter(
    private val onDelete: (Long) -> Unit
) : RecyclerView.Adapter<SessionAdapter.VH>() {

    private var items: List<ShikkoSession> = emptyList()
    private val sdf = SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.getDefault())

    fun submitList(list: List<ShikkoSession>) { items = list; notifyDataSetChanged() }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_session, parent, false)
        return VH(v)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position], onDelete)
    }

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        private val tvDate     = view.findViewById<TextView>(R.id.tvDate)
        private val tvReps     = view.findViewById<TextView>(R.id.tvReps)
        private val tvAccuracy = view.findViewById<TextView>(R.id.tvAccuracy)
        private val tvDuration = view.findViewById<TextView>(R.id.tvDuration)
        private val tvDelete   = view.findViewById<TextView>(R.id.tvDelete)
        private val sdf = SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.getDefault())

        fun bind(session: ShikkoSession, onDelete: (Long) -> Unit) {
            tvDate.text     = sdf.format(Date(session.timestamp))
            tvReps.text     = "✓ ${session.correctReps}   ✗ ${session.incorrectReps}"
            tvAccuracy.text = "%.0f%%".format(session.accuracy)
            val m = session.durationSeconds / 60; val s = session.durationSeconds % 60
            tvDuration.text = "%02d:%02d".format(m, s)
            tvDelete.setOnClickListener { onDelete(session.id) }
        }
    }
}
