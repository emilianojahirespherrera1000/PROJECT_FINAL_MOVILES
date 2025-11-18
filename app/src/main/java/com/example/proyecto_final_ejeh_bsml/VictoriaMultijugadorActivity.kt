package com.example.proyecto_final_ejeh_bsml

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class VictoriaMultijugadorActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_victoria_multijugador)

        // Vistas
        val txtTitulo: TextView = findViewById(R.id.txtTituloVictoria)
        val txtGanador: TextView = findViewById(R.id.txtGanador)
        val txtMotivo: TextView = findViewById(R.id.txtMotivo)
        val txtPuntosJ1: TextView = findViewById(R.id.txtPuntosFinalJ1)
        val txtPuntosJ2: TextView = findViewById(R.id.txtPuntosFinalJ2)
        val btnMenu: MaterialButton = findViewById(R.id.btnVolverMenu)
        val btnJugarOtraVez: MaterialButton = findViewById(R.id.btnJugarOtraVez)

        // Obtener datos del Intent
        val ganador = intent.getIntExtra("GANADOR", 0)
        val puntosJ1 = intent.getIntExtra("PUNTOS_J1", 0)
        val puntosJ2 = intent.getIntExtra("PUNTOS_J2", 0)
        val motivo = intent.getStringExtra("MOTIVO") ?: "¡Fin del juego!"

        // Mostrar datos
        txtPuntosJ1.text = "$puntosJ1 Pts"
        txtPuntosJ2.text = "$puntosJ2 Pts"
        txtMotivo.text = motivo

        when (ganador) {
            1 -> {
                txtTitulo.text = "¡Felicidades!"
                txtGanador.text = "¡Gana el Jugador 1!"
            }
            2 -> {
                txtTitulo.text = "¡Felicidades!"
                txtGanador.text = "¡Gana el Jugador 2!"
            }
            else -> {
                // Empate
                txtTitulo.text = "¡Es un empate!"
                txtGanador.text = "Ambos jugadores lo hicieron bien"
            }
        }

        // Botones
        btnMenu.setOnClickListener {
            // Vuelve a MainActivity (asegúrate de que esté configurado para no apilar)
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        btnJugarOtraVez.setOnClickListener {
            // Cierra esta pantalla y vuelve (el MultijugadorActivity ya está cerrado)
            // Esto simplemente te llevará de vuelta al Menú Principal.
            // Para una revancha real, tendrías que iniciar MultijugadorActivity de nuevo
            // pasando la dificultad. Por ahora, esto es más simple.
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }
    }
}