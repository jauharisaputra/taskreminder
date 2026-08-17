package com.example.taskreminder.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.taskreminder.databinding.ActivitySettingsBinding
import com.example.taskreminder.data.local.pref.PreferenceManager // Pastikan import ini sesuai

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var prefManager: PreferenceManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Inisialisasi ViewBinding
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inisialisasi PreferenceManager
        prefManager = PreferenceManager(this)

        // 1. Ambil data yang sudah tersimpan
        binding.etUserName.setText(prefManager.userName)
        binding.switchNotif.isChecked = prefManager.isNotificationEnabled

        // 2. Aksi ketika tombol "Simpan" ditekan
        binding.btnSave.setOnClickListener {
            val nameInput = binding.etUserName.text.toString()
            val isNotifOn = binding.switchNotif.isChecked

            // Simpan ke Shared Preferences menggunakan gaya properti
            prefManager.userName = nameInput
            prefManager.isNotificationEnabled = isNotifOn

            // Tampilkan pesan konfirmasi
            Toast.makeText(this, "Pengaturan berhasil disimpan!", Toast.LENGTH_SHORT).show()
        }
    }
}