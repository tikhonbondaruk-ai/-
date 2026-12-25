package com.example.greetingcard

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val spinner = findViewById<Spinner>(R.id.spinnerTemplate)
        val etCustomWish = findViewById<EditText>(R.id.etCustomWish)
        val cbSound = findViewById<CheckBox>(R.id.cbSoundEnabled)
        val btnSave = findViewById<Button>(R.id.btnSaveSettings)
        val btnBack = findViewById<Button>(R.id.btnBack)

        val names = listOf("Новый год", "День рождения", "8 Марта", "Просто праздник")
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, names).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        val prefs = getSharedPreferences("CardPrefs", MODE_PRIVATE)
        spinner.setSelection(prefs.getInt("selected_template", 0).coerceIn(0, names.size - 1))
        etCustomWish.setText(prefs.getString("custom_wish", ""))
        cbSound.isChecked = prefs.getBoolean("sound_enabled", true)

        btnSave.setOnClickListener {
            prefs.edit()
                .putInt("selected_template", spinner.selectedItemPosition)
                .putString("custom_wish", etCustomWish.text.toString().trim())
                .putBoolean("sound_enabled", cbSound.isChecked)
                .apply()
            Toast.makeText(this, "Настройки сохранены", Toast.LENGTH_SHORT).show()
            finish()
        }

        btnBack.setOnClickListener { finish() }
    }
}