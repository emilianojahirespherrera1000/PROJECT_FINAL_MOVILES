package com.example.proyecto_final_ejeh_bsml

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.appbar.MaterialToolbar
import kotlin.random.Random

class MultijugadorActivity : AppCompatActivity() {

    private lateinit var tablero: GridLayout
    private lateinit var txtMinas: TextView
    private lateinit var btnReiniciar: MaterialButton
    private lateinit var btnModoMarca: MaterialButton
    private lateinit var toolbar: MaterialToolbar

    // --- CAMBIOS PARA PUNTOS ---
    private lateinit var txtPuntosJ1: TextView
    private lateinit var txtPuntosJ2: TextView
    private lateinit var panelJugador1: LinearLayout
    private lateinit var panelJugador2: LinearLayout

    private var puntosJugador1 = 0
    private var puntosJugador2 = 0
    private var puntosEnEsteTurno = 0
    // --- FIN CAMBIOS PARA PUNTOS ---

    private var filas = 8
    private var columnas = 8
    private var numeroMinas = 10
    private var modoMarca = false
    private var juegoTerminado = false
    private var juegoIniciado = false

    private var jugadorActual = 1 // 1 o 2

    private lateinit var tableroLogico: Array<IntArray>
    private lateinit var tableroVisible: Array<BooleanArray>
    private lateinit var tableroMarcado: Array<BooleanArray>
    private lateinit var botones: Array<Array<Button>>

    // --- ELIMINAMOS EL TIMER, YA NO SE MUESTRA ---
    // private var segundos = 0
    // private val handler = Handler(Looper.getMainLooper())
    // ... timerRunnable ...

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_multijugador)

        inicializarVistas()
        configurarNivel()
        inicializarJuego()
        configurarListeners()
    }

    private fun inicializarVistas() {
        tablero = findViewById(R.id.tablero)
        txtMinas = findViewById(R.id.txtMinas)
        btnReiniciar = findViewById(R.id.btnReiniciar)
        btnModoMarca = findViewById(R.id.btnModoMarca)
        toolbar = findViewById(R.id.toolbar)

        // --- CAMBIOS PARA PUNTOS ---
        txtPuntosJ1 = findViewById(R.id.txtPuntosJ1)
        txtPuntosJ2 = findViewById(R.id.txtPuntosJ2)
        panelJugador1 = findViewById(R.id.panelJugador1)
        panelJugador2 = findViewById(R.id.panelJugador2)
        // --- FIN CAMBIOS PARA PUNTOS ---

        toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun configurarNivel() {
        val nivel = intent.getStringExtra("nivel") ?: "medio"

        when (nivel) {
            "facil" -> {
                filas = 8; columnas = 8; numeroMinas = 10; toolbar.title = "Multijugador Fácil"
            }
            "medio" -> {
                filas = 12; columnas = 12; numeroMinas = 20; toolbar.title = "Multijugador Medio"
            }
            "dificil" -> {
                filas = 16; columnas = 16; numeroMinas = 40; toolbar.title = "Multijugador Difícil"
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
        juegoTerminado = false
        juegoIniciado = false
        jugadorActual = 1

        // --- CAMBIOS PARA PUNTOS ---
        puntosJugador1 = 0
        puntosJugador2 = 0
        actualizarVistasPuntos() // Actualiza UI y resalta al J1
        // --- FIN CAMBIOS PARA PUNTOS ---
    }

    // ... colocarMinas() y calcularNumeros() (Sin cambios) ...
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
                                tableroLogico[ni][nj] == -1
                            ) {
                                contador++
                            }
                        }
                    }
                    tableroLogico[i][j] = contador
                }
            }
        }
    }


    // ... crearInterfazTablero() y calcularTamañoCelda() (Sin cambios) ...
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
        val padding = 48
        return (anchoPantalla - padding) / columnas
    }

    // --- LÓGICA DE JUEGO MODIFICADA ---
    private fun manejarClickCelda(fila: Int, col: Int) {
        if (juegoTerminado || tableroVisible[fila][col] || tableroMarcado[fila][col]) {
            return
        }

        if (modoMarca) {
            toggleMarca(fila, col)
            return
        }

        if (tableroLogico[fila][col] == -1) {
            // El jugador tocó una mina
            revelarMina(fila, col)
            finalizarJuego(false) // 'false' significa que alguien perdió por mina
        } else {
            // Revelar celda y sumar puntos
            puntosEnEsteTurno = 0 // Reiniciar contador de turno
            revelarCelda(fila, col) // Esta función ahora sumará a 'puntosEnEsteTurno'

            if (jugadorActual == 1) {
                puntosJugador1 += puntosEnEsteTurno
            } else {
                puntosJugador2 += puntosEnEsteTurno
            }

            actualizarVistasPuntos()

            // Verificar si el juego terminó por victoria (tablero despejado)
            if (verificarVictoria()) {
                finalizarJuego(true) // 'true' significa tablero despejado
            } else {
                // Si el juego no ha terminado, pasa el turno
                cambiarTurno()
            }
        }
    }

    private fun cambiarTurno() {
        jugadorActual = if (jugadorActual == 1) 2 else 1
        Toast.makeText(this, "Turno del Jugador $jugadorActual", Toast.LENGTH_SHORT).show()
        actualizarVistasPuntos() // Actualiza los resaltados
    }

    private fun actualizarVistasPuntos() {
        txtPuntosJ1.text = puntosJugador1.toString()
        txtPuntosJ2.text = puntosJugador2.toString()

        if (jugadorActual == 1) {
            panelJugador1.setBackgroundResource(R.drawable.bg_turno_activo)
            panelJugador2.setBackgroundColor(ContextCompat.getColor(this, R.color.surface))
        } else {
            panelJugador2.setBackgroundResource(R.drawable.bg_turno_activo)
            panelJugador1.setBackgroundColor(ContextCompat.getColor(this, R.color.surface))
        }
    }

    // ... toggleMarca() y contarMarcas() (Sin cambios) ...
    private fun toggleMarca(fila: Int, col: Int) {
        tableroMarcado[fila][col] = !tableroMarcado[fila][col]
        if (tableroMarcado[fila][col]) {
            botones[fila][col].apply {
                text = "🚩"
                setBackgroundResource(R.drawable.bg_celda_bandera)
            }
        } else {
            botones[fila][col].apply {
                text = ""
                setBackgroundResource(R.drawable.bg_celda_oculta)
            }
        }
        val minasRestantes = numeroMinas - contarMarcas()
        txtMinas.text = minasRestantes.toString()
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

    // --- REVELAR CELDA AHORA SUMA PUNTOS ---
    private fun revelarCelda(fila: Int, col: Int) {
        if (fila !in 0 until filas || col !in 0 until columnas ||
            tableroVisible[fila][col] || tableroMarcado[fila][col]) {
            return
        }

        tableroVisible[fila][col] = true
        val valor = tableroLogico[fila][col]

        // Sumar puntos
        if (valor == 0) {
            puntosEnEsteTurno += 1 // 1 punto por celda vacía
        } else if (valor > 0) {
            puntosEnEsteTurno += valor // Puntos equivalentes al número
        }

        botones[fila][col].apply {
            setBackgroundResource(R.drawable.bg_celda_revelada)
            isEnabled = false
            if (valor > 0) {
                text = valor.toString()
                setTextColor(obtenerColorNumero(valor))
            }
        }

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

    // ... obtenerColorNumero() y revelarMina() (Sin cambios) ...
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

    // ... revelarTodasLasMinas() (Sin cambios) ...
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

    // --- VERIFICAR VICTORIA AHORA DEVUELVE BOOLEAN ---
    private fun verificarVictoria(): Boolean {
        var celdasPorRevelar = 0
        for (i in 0 until filas) {
            for (j in 0 until columnas) {
                if (!tableroVisible[i][j] && tableroLogico[i][j] != -1) {
                    celdasPorRevelar++
                }
            }
        }
        return celdasPorRevelar == 0
    }

    // --- FINALIZAR JUEGO AHORA LANZA UNA NUEVA ACTIVITY ---
    private fun finalizarJuego(tableroDespejado: Boolean) {
        if (juegoTerminado) return // Evitar llamadas múltiples
        juegoTerminado = true
        // handler.removeCallbacks(timerRunnable) // Ya no hay timer

        val intent = Intent(this, VictoriaMultijugadorActivity::class.java)
        var ganador = 0
        val motivo: String

        if (tableroDespejado) {
            // Si el tablero se despejó, el ganador es quien tiene más puntos
            ganador = when {
                puntosJugador1 > puntosJugador2 -> 1
                puntosJugador2 > puntosJugador1 -> 2
                else -> 0 // Empate
            }
            motivo = "¡Tablero despejado!"
        } else {
            // Si tocó una mina, el jugador actual pierde
            revelarTodasLasMinas()
            ganador = if (jugadorActual == 1) 2 else 1
            motivo = "¡BOOM! El Jugador $jugadorActual tocó una mina."
        }

        intent.putExtra("GANADOR", ganador)
        intent.putExtra("PUNTOS_J1", puntosJugador1)
        intent.putExtra("PUNTOS_J2", puntosJugador2)
        intent.putExtra("MOTIVO", motivo)

        startActivity(intent)
        finish() // Cierra la pantalla de juego
    }

    // ... configurarListeners() (Sin cambios) ...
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
        // handler.removeCallbacks(timerRunnable) // Ya no hay timer
    }
}