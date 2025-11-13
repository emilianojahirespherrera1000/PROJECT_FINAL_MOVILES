package com.example.proyecto_final_ejeh_bsml

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.proyecto_final_ejeh_bsml.models.Pregunta

class AprendizajeActivity : AppCompatActivity() {

    private lateinit var rvPreguntas: RecyclerView
    private lateinit var btnEjercicioRapido: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_aprendizaje)

        rvPreguntas = findViewById(R.id.rvPreguntas)
        btnEjercicioRapido = findViewById(R.id.btnEjercicioRapido)

        // Lista de preguntas (ejemplos didácticos)
        val preguntas = listOf(
            Pregunta(
                titulo = "¿Qué significa el número 1 en una celda?",
                explicacion = "Indica que exactamente 1 de las 8 celdas alrededor contiene una mina. Busca patrones y confirma con marcadores.",
                ejemplo = "Si tienes 1 junto a una celda ya abierta, marca la única celda posible como mina."
            ),
            Pregunta(
                titulo = "Patrón común: '1 - 2 - 1'",
                explicacion = "El patrón 1-2-1 a menudo indica minas en las esquinas de la fila entre los 1s.",
                ejemplo = "En una fila con celdas consecutivas 1-2-1, las celdas diagonales suelen ser minas."
            ),
            Pregunta(
                titulo = "Estrategia para espacios inciertos",
                explicacion = "Cuando no hay deducción segura, evalúa probabilidades y elige celdas en los bordes o utiliza banderas para reducir riesgo.",
                ejemplo = "Si quedan 2 celdas posibles y el resto está resuelto, la probabilidad de mina es 50% en cada una."
            ),
            Pregunta(
                titulo = "Relación con matemáticas: probabilidad básica",
                explicacion = "Al quedarte con opciones limitadas, aplica conteo simple para estimar riesgo y toma decisiones informadas.",
                ejemplo = "Si quedan 3 celdas y necesitas 1 mina, probabilidad = 1/3 ≈ 33%."
            )
        )

        val adapter = PreguntaAdapter(this, preguntas) { pregunta, pos ->
            // Manejo centralizado: mostramos ejemplo o abrimos un diálogo
            val text = if (!pregunta.ejemplo.isNullOrBlank()) {
                "${pregunta.titulo}\n\n${pregunta.explicacion}\n\nEjemplo:\n${pregunta.ejemplo}"
            } else {
                "${pregunta.titulo}\n\n${pregunta.explicacion}"
            }
            AlertDialog.Builder(this)
                .setTitle("Detalle")
                .setMessage(text)
                .setPositiveButton("Entendido", null)
                .setNegativeButton("Abrir ejercicio") { _, _ ->
                    // Aquí podrías iniciar una Activity con un mini-ejercicio
                    Toast.makeText(this, "Función: abrir ejercicio (pendiente)", Toast.LENGTH_SHORT).show()
                }
                .show()
        }

        rvPreguntas.layoutManager = LinearLayoutManager(this)
        rvPreguntas.adapter = adapter

        btnEjercicioRapido.setOnClickListener {
            // ejemplo simple: lanzar un mini ejercicio o mostrar consejo
            AlertDialog.Builder(this)
                .setTitle("Ejercicio rápido")
                .setMessage("Se abrirá un tablero pequeño para practicar un patrón. ¿Deseas continuar?")
                .setPositiveButton("Sí") { _, _ ->
                    // iniciar la activity de Juego con parámetros (por implementar)
                    Toast.makeText(this, "Iniciando ejercicio rápido (pendiente)", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("No", null)
                .show()
        }
    }
}
