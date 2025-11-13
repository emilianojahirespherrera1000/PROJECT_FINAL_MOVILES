package com.example.proyecto_final_ejeh_bsml

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.proyecto_final_ejeh_bsml.models.Pregunta

class PreguntaAdapter(
    private val context: Context,
    private val items: List<Pregunta>,
    private val listener: (Pregunta, Int) -> Unit
) : RecyclerView.Adapter<PreguntaAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvPregunta: TextView = view.findViewById(R.id.tvPregunta)
        val tvExplicacion: TextView = view.findViewById(R.id.tvExplicacionBreve)
        val btnEjemplo: Button = view.findViewById(R.id.btnMostrarEjemplo)
        val btnResolver: Button = view.findViewById(R.id.btnResolver)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(context).inflate(R.layout.item_pregunta, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val p = items[position]
        holder.tvPregunta.text = p.titulo
        holder.tvExplicacion.text = p.explicacion
        holder.btnEjemplo.setOnClickListener { listener(p, position) } // ver ejemplo
        holder.btnResolver.setOnClickListener { listener(p, position) } // intenta resolver
    }

    override fun getItemCount(): Int = items.size
}
