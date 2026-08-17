package com.ricardopires.bibliotecaapp.ui

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatDelegate
import com.ricardopires.bibliotecaapp.databinding.ActivitySettingsBinding

class SettingsActivity : BaseActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private val prefs by lazy { getSharedPreferences("preferencias_app", Context.MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Configuração de ActionBar nativa
        supportActionBar?.apply {
            title = "Definições"
            setDisplayHomeAsUpEnabled(true) // Ativa a seta de retroceder
        }

        val isDark = prefs.getBoolean("modo_escuro", false)
        binding.switchModoEscuro.isChecked = isDark

        binding.switchModoEscuro.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("modo_escuro", isChecked).apply()
            // Aplicar tema imediatamente
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish() // Fecha esta activity e volta para a MainActivity
        return true
    }
}