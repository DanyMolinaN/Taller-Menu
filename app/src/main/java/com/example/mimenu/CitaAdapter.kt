package com.example.mimenu

import android.view.ContextMenu
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.google.android.material.color.MaterialColors

class CitaAdapter(
    private val citas: MutableList<Cita>,
    private val alClick: (Cita) -> Unit,
    private val alCrearMenuContextual: (ContextMenu, Cita) -> Unit,
    private val alClickMas: (View, Cita) -> Unit
) : RecyclerView.Adapter<CitaAdapter.CitaViewHolder>() {

    private val seleccionadas = mutableSetOf<Int>()

    class CitaViewHolder(vista: View) : RecyclerView.ViewHolder(vista) {
        val card: MaterialCardView = vista.findViewById(R.id.card)
        val badgeEstado: MaterialCardView = vista.findViewById(R.id.badge_estado)
        val estado: TextView = vista.findViewById(R.id.tv_estado)
        val especialidad: TextView = vista.findViewById(R.id.tv_especialidad)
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
        val context = holder.itemView.context

        holder.titulo.text = cita.titulo
        holder.fecha.text = cita.fecha

        if (cita.especialidad.isBlank()) {
            holder.especialidad.visibility = View.GONE
        } else {
            holder.especialidad.visibility = View.VISIBLE
            holder.especialidad.text = cita.especialidad
        }

        holder.estado.setText(
            if (cita.confirmada) R.string.estado_confirmada else R.string.estado_pendiente
        )
        val bgRes = if (cita.confirmada) R.color.estado_confirmada_bg else R.color.estado_pendiente_bg
        val fgRes = if (cita.confirmada) R.color.estado_confirmada_fg else R.color.estado_pendiente_fg
        holder.badgeEstado.setCardBackgroundColor(ContextCompat.getColor(context, bgRes))
        holder.estado.setTextColor(ContextCompat.getColor(context, fgRes))

        val estaSeleccionada = cita.id in seleccionadas
        val fondoAttr = if (estaSeleccionada) {
            com.google.android.material.R.attr.colorSecondaryContainer
        } else {
            com.google.android.material.R.attr.colorSurfaceContainerLowest
        }
        val bordeAttr = if (estaSeleccionada) {
            androidx.appcompat.R.attr.colorPrimary
        } else {
            com.google.android.material.R.attr.colorOutlineVariant
        }
        holder.card.setCardBackgroundColor(MaterialColors.getColor(holder.card, fondoAttr))
        holder.card.strokeColor = MaterialColors.getColor(holder.card, bordeAttr)
        val densidad = context.resources.displayMetrics.density
        holder.card.strokeWidth = ((if (estaSeleccionada) 2f else 1f) * densidad).toInt()

        holder.card.setOnClickListener { alClick(cita) }
        holder.card.setOnCreateContextMenuListener { menu, _, _ ->
            alCrearMenuContextual(menu, cita)
        }
        holder.mas.setOnClickListener { alClickMas(it, cita) }
    }

    override fun getItemCount() = citas.size

    fun siguienteId(): Int = (citas.maxOfOrNull { it.id } ?: 0) + 1

    fun agregarAlInicio(cita: Cita) {
        citas.add(0, cita)
        notifyItemInserted(0)
    }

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
        citas.removeAll { it.id == cita.id }
        seleccionadas.remove(cita.id)
        notifyDataSetChanged()
    }

    fun cambiarEstado(cita: Cita, confirmada: Boolean) {
        val i = citas.indexOfFirst { it.id == cita.id }
        if (i >= 0) {
            citas[i] = cita.copy(confirmada = confirmada)
            notifyItemChanged(i)
        }
    }
}
