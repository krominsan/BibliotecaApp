package com.ricardopires.bibliotecaapp.ui

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate

open class BaseActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        aplicarTemaGuardado()
        super.onCreate(savedInstanceState)
    }

    private fun aplicarTemaGuardado() {
        val prefs = getSharedPreferences("preferencias_app", Context.MODE_PRIVATE)
        val modoEscuro = prefs.getBoolean("modo_escuro", false)
        AppCompatDelegate.setDefaultNightMode(
            if (modoEscuro) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )
    }
}