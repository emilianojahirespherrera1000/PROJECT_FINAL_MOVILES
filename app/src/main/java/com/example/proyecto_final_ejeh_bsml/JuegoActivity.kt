package com.example.proyecto_final_ejeh_bsml

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.GridLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.appbar.MaterialToolbar
import kotlin.random.Random

class JuegoActivity : AppCompatActivity() {

    private lateinit var tablero: GridLayout
    private lateinit var txtMinas: TextView
    private lateinit var txtTiempo: TextView
    private lateinit var txtCeldasRestantes: TextView
    private lateinit var btnReiniciar: MaterialButton
    private lateinit var btnModoMarca: MaterialButton
    private lateinit var toolbar: MaterialToolbar

    private var filas = 8
    private var columnas = 8
    private var numeroMinas = 10
    private var modoMarca = false
    private var juegoTerminado = false
    private var juegoIniciado = false

    private lateinit var tableroLogico: Array<IntArray>
    private lateinit var tableroVisible: Array<BooleanArray>
    private lateinit var tableroMarcado: Array<BooleanArray>
    private lateinit var botones: Array<Array<Button>>

    private var segundos = 0
    private val handler = Handler(Looper.getMainLooper())
    private val timerRunnable = object : Runnable {
        override fun run() {
            if (juegoIniciado && !juegoTerminado) {
                segundos++
                actualizarTiempo()
                handler.postDelayed(this, 1000)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_juego)

        inicializarVistas()
        configurarNivel()
        inicializarJuego()
        configurarListeners()
    }

    private fun inicializarVistas() {
        tablero = findViewById(R.id.tablero)
        txtMinas = findViewById(R.id.txtMinas)
        txtTiempo = findViewById(R.id.txtTiempo)
        txtCeldasRestantes = findViewById(R.id.txtCeldasRestantes)
        btnReiniciar = findViewById(R.id.btnReiniciar)
        btnModoMarca = findViewById(R.id.btnModoMarca)
        toolbar = findViewById(R.id.toolbar)

        toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun configurarNivel() {
        val nivel = intent.getStringExtra("nivel") ?: "medio"

        when (nivel) {
            "facil" -> {
                filas = 8
                columnas = 8
                numeroMinas = 10
                toolbar.title = "Nivel Fácil"
            }
            "medio" -> {
                filas = 12
                columnas = 12
                numeroMinas = 20
                toolbar.title = "Nivel Medio"
            }
            "dificil" -> {
                filas = 16
                columnas = 16
                numeroMinas = 40
                toolbar.title = "Nivel Difícil"
            }
        }
    }

    private fun inicializarJuego() {
        tablero.removeAllViews()
        tablero.columnCount = columnas
        tablero.rowCount = filas

        tableroLogico = Array(filas) { IntArray(columnas) }
        tableroVisible = Array(filas) { BooleanArray(columnas) }
        tableroMarcado = Array(filas) { BooleanArray(columnas) }
        botones = Array(filas) { Array(columnas) { Button(this) } }

        colocarMinas()
        calcularNumeros()
        crearInterfazTablero()

        txtMinas.text = numeroMinas.toString()
        txtCeldasRestantes.text = ((filas * columnas) - numeroMinas).toString()
        segundos = 0
        actualizarTiempo()
        juegoTerminado = false
        juegoIniciado = false
    }

    private fun colocarMinas() {
        var minasColocadas = 0
        while (minasColocadas < numeroMinas) {
            val fila = Random.nextInt(filas)
            val col = Random.nextInt(columnas)

            if (tableroLogico[fila][col] != -1) {
                tableroLogico[fila][col] = -1
                minasColocadas++
            }
        }
    }

    private fun calcularNumeros() {
        for (i in 0 until filas) {
            for (j in 0 until columnas) {
                if (tableroLogico[i][j] != -1) {
                    var contador = 0
                    for (di in -1..1) {
                        for (dj in -1..1) {
                            val ni = i + di
                            val nj = j + dj
                            if (ni in 0 until filas && nj in 0 until columnas &&
                                tableroLogico[ni][nj] == -1) {
                                contador++
                            }
                        }
                    }
                    tableroLogico[i][j] = contador
                }
            }
        }
    }

    private fun crearInterfazTablero() {
        val tamañoCelda = calcularTamañoCelda()

        for (i in 0 until filas) {
            for (j in 0 until columnas) {
                val celda = Button(this).apply {
                    layoutParams = GridLayout.LayoutParams().apply {
                        width = tamañoCelda
                        height = tamañoCelda
                        setMargins(2, 2, 2, 2)
                    }
                    setBackgroundResource(R.drawable.bg_celda_oculta)
                    textSize = 16f
                    setTextColor(getColor(R.color.text_primary))

                    setOnClickListener {
                        if (!juegoIniciado) {
                            juegoIniciado = true
                            handler.post(timerRunnable)
                        }
                        manejarClickCelda(i, j)
                    }

                    setOnLongClickListener {
                        if (!tableroVisible[i][j] && !juegoTerminado) {
                            toggleMarca(i, j)
                        }
                        true
                    }
                }

                botones[i][j] = celda
                tablero.addView(celda)
            }
        }
    }

    private fun calcularTamañoCelda(): Int {
        val displayMetrics = resources.displayMetrics
        val anchoPantalla = displayMetrics.widthPixels
        val padding = 48 // padding total
        return (anchoPantalla - padding) / columnas
    }

    private fun manejarClickCelda(fila: Int, col: Int) {
        if (juegoTerminado || tableroVisible[fila][col] || tableroMarcado[fila][col]) {
            return
        }

        if (modoMarca) {
            toggleMarca(fila, col)
            return
        }

        if (tableroLogico[fila][col] == -1) {
            revelarMina(fila, col)
            finalizarJuego(false)
        } else {
            revelarCelda(fila, col)
            verificarVictoria()
        }
    }

    private fun toggleMarca(fila: Int, col: Int) {
        tableroMarcado[fila][col] = !tableroMarcado[fila][col]

        if (tableroMarcado[fila][col]) {
            botones[fila][col].apply {
                text = "🚩"
                setBackgroundResource(R.drawable.bg_celda_bandera)
            }
            val minasRestantes = numeroMinas - contarMarcas()
            txtMinas.text = minasRestantes.toString()
        } else {
            botones[fila][col].apply {
                text = ""
                setBackgroundResource(R.drawable.bg_celda_oculta)
            }
            val minasRestantes = numeroMinas - contarMarcas()
            txtMinas.text = minasRestantes.toString()
        }
    }

    private fun contarMarcas(): Int {
        var contador = 0
        for (i in 0 until filas) {
            for (j in 0 until columnas) {
                if (tableroMarcado[i][j]) contador++
            }
        }
        return contador
    }

    private fun revelarCelda(fila: Int, col: Int) {
        if (fila !in 0 until filas || col !in 0 until columnas ||
            tableroVisible[fila][col] || tableroMarcado[fila][col]) {
            return
        }

        tableroVisible[fila][col] = true
        val valor = tableroLogico[fila][col]

        botones[fila][col].apply {
            setBackgroundResource(R.drawable.bg_celda_revelada)
            isEnabled = false

            if (valor > 0) {
                text = valor.toString()
                setTextColor(obtenerColorNumero(valor))
            }
        }

        actualizarCeldasRestantes()

        if (valor == 0) {
            for (di in -1..1) {
                for (dj in -1..1) {
                    if (di != 0 || dj != 0) {
                        revelarCelda(fila + di, col + dj)
                    }
                }
            }
        }
    }

    private fun obtenerColorNumero(numero: Int): Int {
        return when (numero) {
            1 -> getColor(R.color.numero_1)
            2 -> getColor(R.color.numero_2)
            3 -> getColor(R.color.numero_3)
            4 -> getColor(R.color.numero_4)
            5 -> getColor(R.color.numero_5)
            6 -> getColor(R.color.numero_6)
            7 -> getColor(R.color.numero_7)
            8 -> getColor(R.color.numero_8)
            else -> getColor(R.color.text_primary)
        }
    }

    private fun revelarMina(fila: Int, col: Int) {
        botones[fila][col].apply {
            text = "💣"
            setBackgroundResource(R.drawable.bg_celda_mina)
        }
    }

    private fun revelarTodasLasMinas() {
        for (i in 0 until filas) {
            for (j in 0 until columnas) {
                if (tableroLogico[i][j] == -1 && !tableroMarcado[i][j]) {
                    botones[i][j].apply {
                        text = "💣"
                        setBackgroundResource(R.drawable.bg_celda_mina)
                    }
                }
            }
        }
    }

    private fun actualizarCeldasRestantes() {
        var celdasRestantes = 0
        for (i in 0 until filas) {
            for (j in 0 until columnas) {
                if (!tableroVisible[i][j] && tableroLogico[i][j] != -1) {
                    celdasRestantes++
                }
            }
        }
        txtCeldasRestantes.text = celdasRestantes.toString()
    }

    private fun verificarVictoria() {
        var celdasPorRevelar = 0
        for (i in 0 until filas) {
            for (j in 0 until columnas) {
                if (!tableroVisible[i][j] && tableroLogico[i][j] != -1) {
                    celdasPorRevelar++
                }
            }
        }

        if (celdasPorRevelar == 0) {
            finalizarJuego(true)
        }
    }

    private fun finalizarJuego(victoria: Boolean) {
        juegoTerminado = true
        handler.removeCallbacks(timerRunnable)

        if (!victoria) {
            revelarTodasLasMinas()
        }

        val mensaje = if (victoria) {
            "¡Felicidades! Has ganado\n\nTiempo: ${formatearTiempo()}"
        } else {
            "¡Boom! Has perdido\n\nInténtalo de nuevo"
        }

        AlertDialog.Builder(this)
            .setTitle(if (victoria) "¡Victoria!" else "Game Over")
            .setMessage(mensaje)
            .setPositiveButton("Nueva partida") { _, _ ->
                inicializarJuego()
            }
            .setNegativeButton("Salir") { _, _ ->
                finish()
            }
            .setCancelable(false)
            .show()
    }

    private fun actualizarTiempo() {
        txtTiempo.text = formatearTiempo()
    }

    private fun formatearTiempo(): String {
        val minutos = segundos / 60
        val segs = segundos % 60
        return String.format("%02d:%02d", minutos, segs)
    }

    private fun configurarListeners() {
        btnReiniciar.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Reiniciar partida")
                .setMessage("¿Estás seguro de que quieres reiniciar?")
                .setPositiveButton("Sí") { _, _ ->
                    inicializarJuego()
                }
                .setNegativeButton("No", null)
                .show()
        }

        btnModoMarca.setOnClickListener {
            modoMarca = !modoMarca
            btnModoMarca.text = if (modoMarca) "Modo: Marcar 🚩" else "Modo: Abrir"
            btnModoMarca.setBackgroundColor(
                if (modoMarca) getColor(R.color.warning) else getColor(R.color.primary)
            )
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(timerRunnable)
    }
}