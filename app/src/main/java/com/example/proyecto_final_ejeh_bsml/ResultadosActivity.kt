package com.example.proyecto_final_ejeh_bsml

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class ResultadosActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_resultados)

        val btnReintentar = findViewById<Button>(R.id.btnReintentar)
        btnReintentar.setOnClickListener {
            startActivity(Intent(this, JuegoActivity::class.java))
            finish()
        }
    }
}
