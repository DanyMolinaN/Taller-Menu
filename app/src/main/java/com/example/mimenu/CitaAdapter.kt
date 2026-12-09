package com.example.mimenu

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.google.android.material.color.MaterialColors

class CitaAdapter(
    private val citas: MutableList<Cita>,
    private val alClick: (Cita) -> Unit,
    private val alClickLargo: (Cita) -> Unit,
    private val alClickMas: (View, Cita) -> Unit
) : RecyclerView.Adapter<CitaAdapter.CitaViewHolder>() {

    private val seleccionadas = mutableSetOf<Int>()

    class CitaViewHolder(vista: View) : RecyclerView.ViewHolder(vista) {
        val card: MaterialCardView = vista.findViewById(R.id.card)
        val titulo: TextView = vista.findViewById(R.id.tv_titulo)
        val fecha: TextView = vista.findViewById(R.id.tv_fecha)
        val mas: ImageButton = vista.findViewById(R.id.btn_mas)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CitaViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cita, parent, false)
        return CitaViewHolder(vista)
    }

    override fun onBindViewHolder(holder: CitaViewHolder, position: Int) {
        val cita = citas[position]
        holder.titulo.text = cita.titulo
        holder.fecha.text = cita.fecha

        val atributo = if (cita.id in seleccionadas)
            com.google.android.material.R.attr.colorSecondaryContainer
        else
            com.google.android.material.R.attr.colorSurfaceContainerLow
        holder.card.setCardBackgroundColor(MaterialColors.getColor(holder.card, atributo))

        holder.card.setOnClickListener { alClick(cita) }
        holder.card.setOnLongClickListener { alClickLargo(cita); true }
        holder.mas.setOnClickListener { alClickMas(it, cita) }
    }

    override fun getItemCount() = citas.size

    fun alternar(id: Int) {
        if (!seleccionadas.add(id)) seleccionadas.remove(id)
        notifyDataSetChanged()
    }

    fun cantidadSeleccionadas() = seleccionadas.size

    fun limpiarSeleccion() {
        if (seleccionadas.isNotEmpty()) {
            seleccionadas.clear()
            notifyDataSetChanged()
        }
    }

    fun textoSeleccionadas(): String =
        citas.filter { it.id in seleccionadas }
            .joinToString("\n") { "${it.titulo} - ${it.fecha}" }

    fun eliminarSeleccionadas() {
        citas.removeAll { it.id in seleccionadas }
        seleccionadas.clear()
        notifyDataSetChanged()
    }

    fun eliminar(cita: Cita) {
        citas.remove(cita)
        seleccionadas.remove(cita.id)
        notifyDataSetChanged()
    }
}