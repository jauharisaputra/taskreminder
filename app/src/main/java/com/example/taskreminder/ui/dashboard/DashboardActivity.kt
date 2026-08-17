package com.example.taskreminder.ui.dashboard

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.taskreminder.R
import com.example.taskreminder.TaskReminderApp
import com.example.taskreminder.data.local.db.TaskEntity
import com.example.taskreminder.databinding.ActivityDashboardBinding
import com.example.taskreminder.ui.SettingsActivity
import com.example.taskreminder.worker.ReminderWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private lateinit var adapter: TaskAdapter
    private val app by lazy { application as TaskReminderApp }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupBottomNavigation()
        setupListeners()
        observeDatabaseData()
        seedInitialDummyDataIfNeeded()
    }

    private fun setupRecyclerView() {
        adapter = TaskAdapter(
            onItemCheckedChange = { task, isChecked ->
                lifecycleScope.launch(Dispatchers.IO) {
                    app.database.taskDao().updateTaskCompletionStatus(task.id, isChecked)
                }
            },
            onEditClick = { task ->
                showTaskDialog(task)
            },
            onDeleteClick = { task ->
                lifecycleScope.launch(Dispatchers.IO) {
                    app.database.taskDao().deleteTask(task)
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@DashboardActivity, "Aktivitas berhasil dihapus!", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
        binding.rvTasks.layoutManager = LinearLayoutManager(this)
        binding.rvTasks.adapter = adapter
    }

    private fun setupListeners() {
        binding.fabAddTask.setOnClickListener {
            showTaskDialog(null)
        }

        // TAMBAHAN BARU: Listener untuk tombol sinkronisasi
        binding.btnSync.setOnClickListener {
            runSyncBackgroundTask()
        }
    }

    private fun observeDatabaseData() {
        app.database.taskDao().getAllTasksLiveData().observe(this) { taskList ->
            adapter.submitList(taskList)
            if (taskList.isEmpty()) {
                binding.tvEmptyState.visibility = View.VISIBLE
                binding.rvTasks.visibility = View.GONE
            } else {
                binding.tvEmptyState.visibility = View.GONE
                binding.rvTasks.visibility = View.VISIBLE
            }
        }

        app.database.taskDao().getPendingCountLiveData().observe(this) { pendingCount ->
            binding.tvPendingCount.text = (pendingCount ?: 0).toString()
        }

        app.database.taskDao().getCompletedCountLiveData().observe(this) { completedCount ->
            binding.tvCompletedCount.text = (completedCount ?: 0).toString()
        }
    }

    private fun showTaskDialog(task: TaskEntity?) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_task, null)
        val etTitle = dialogView.findViewById<EditText>(R.id.etTaskTitle)
        val etDesc = dialogView.findViewById<EditText>(R.id.etTaskDesc)
        val etDate = dialogView.findViewById<EditText>(R.id.etTaskDate)
        val tvTitle = dialogView.findViewById<TextView>(R.id.tvDialogTitle)

        if (task != null) {
            tvTitle.text = "Ubah Aktivitas"
            etTitle.setText(task.title)
            etDesc.setText(task.description)
            etDate.setText(task.dueDate)
        }

        AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton("Simpan") { _, _ ->
                val title = etTitle.text.toString()
                val desc = etDesc.text.toString()
                val date = etDate.text.toString()

                if (title.isNotEmpty() && date.isNotEmpty()) {
                    lifecycleScope.launch(Dispatchers.IO) {
                        if (task == null) {
                            val newTask = TaskEntity(title = title, description = desc, dueDate = date, priority = "Sedang")
                            app.database.taskDao().insertTask(newTask)
                            
                            withContext(Dispatchers.Main) {
                                Toast.makeText(this@DashboardActivity, "Aktivitas Disimpan!", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            val updatedTask = task.copy(title = title, description = desc, dueDate = date)
                            app.database.taskDao().updateTask(updatedTask)
                        }
                    }
                } else {
                    Toast.makeText(this, "Judul dan Tanggal tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun setupBottomNavigation() {
        val bottomNav = findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNav)
        bottomNav?.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_aktivitas -> true
                R.id.nav_pengaturan -> {
                    startActivity(Intent(this, SettingsActivity::class.java))
                    true
                }
                R.id.nav_tentang -> {
                    Toast.makeText(this, "Aplikasi TaskReminder v1.0", Toast.LENGTH_SHORT).show()
                    true
                }
                else -> false
            }
        }
    }

    private fun seedInitialDummyDataIfNeeded() {
        lifecycleScope.launch(Dispatchers.IO) {
            val count = app.database.taskDao().getAllTasks().size
            if (count == 0) {
                val dummyTasks = listOf(
                    TaskEntity(title = "Desain Mockup UI", description = "Menyiapkan tata letak", dueDate = "12 Aug 2026", priority = "Tinggi"),
                    TaskEntity(title = "Setup Database Room", description = "Konfigurasi dependensi", dueDate = "12 Aug 2026", priority = "Sedang")
                )
                dummyTasks.forEach { app.database.taskDao().insertTask(it) }
            }
        }
    }

    // ==========================================
    // LOGIKA BACKGROUND TASK (SYARAT UAS POIN 5 & 6)
    // ==========================================
    private fun runSyncBackgroundTask() {
        // Tampilkan loading dan nonaktifkan tombol
        binding.progressBar.visibility = View.VISIBLE
        binding.btnSync.isEnabled = false

        val workData = workDataOf(
            ReminderWorker.KEY_TASK_TITLE to "Sinkronisasi Berhasil",
            ReminderWorker.KEY_TASK_MESSAGE to "Semua aktivitas berhasil diperbarui."
        )

        val reminderRequest = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInputData(workData)
            .build()

        val workManager = WorkManager.getInstance(this)
        workManager.enqueue(reminderRequest)

        // Sembunyikan loading jika WorkManager sudah selesai bekerja
        workManager.getWorkInfoByIdLiveData(reminderRequest.id).observe(this) { workInfo ->
            if (workInfo != null && workInfo.state.isFinished) {
                binding.progressBar.visibility = View.GONE
                binding.btnSync.isEnabled = true
                Toast.makeText(this, "Sinkronisasi Selesai! Cek Notifikasi.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
