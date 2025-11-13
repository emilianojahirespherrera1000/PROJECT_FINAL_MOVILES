package com.example.proyecto_final_ejeh_bsml

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.ChipGroup

class MainActivity : AppCompatActivity() {

    private lateinit var btnJugar: MaterialButton
    private lateinit var btnAprendizaje: MaterialButton
    private lateinit var btnEstadisticas: MaterialButton
    private lateinit var chipGroupDificultad: ChipGroup

    private var nivelSeleccionado = "medio"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        inicializarVistas()
        configurarListeners()
    }

    private fun inicializarVistas() {
        btnJugar = findViewById(R.id.btnJugar)
        btnAprendizaje = findViewById(R.id.btnAprendizaje)
        btnEstadisticas = findViewById(R.id.btnEstadisticas)
        chipGroupDificultad = findViewById(R.id.chipGroupDificultad)
    }

    private fun configurarListeners() {
        // Listener para el selector de dificultad
        chipGroupDificultad.setOnCheckedChangeListener { group, checkedId ->
            nivelSeleccionado = when (checkedId) {
                R.id.chipFacil -> "facil"
                R.id.chipMedio -> "medio"
                R.id.chipDificil -> "dificil"
                else -> "medio"
            }

            mostrarMensajeDificultad()
        }

        // Botón Jugar
        btnJugar.setOnClickListener {
            iniciarJuego()
        }

        // Botón Aprendizaje
        btnAprendizaje.setOnClickListener {
            startActivity(Intent(this, AprendizajeActivity::class.java))
        }

        // Botón Estadísticas
        btnEstadisticas.setOnClickListener {
            startActivity(Intent(this, ResultadosActivity::class.java))
        }
    }

    private fun iniciarJuego() {
        val intent = Intent(this, JuegoActivity::class.java).apply {
            putExtra("nivel", nivelSeleccionado)
        }
        startActivity(intent)
    }

    private fun mostrarMensajeDificultad() {
        val mensaje = when (nivelSeleccionado) {
            "facil" -> "Nivel Fácil: 8x8, 10 minas"
            "medio" -> "Nivel Medio: 12x12, 20 minas"
            "dificil" -> "Nivel Difícil: 16x16, 40 minas"
            else -> ""
        }

        if (mensaje.isNotEmpty()) {
            Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
        }
    }
}
