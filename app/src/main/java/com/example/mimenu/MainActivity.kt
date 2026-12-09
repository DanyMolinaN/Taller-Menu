package com.example.mimenu

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.view.ActionMode
import androidx.appcompat.widget.PopupMenu
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: CitaAdapter
    private var actionMode: ActionMode? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Respeta barra de estado, de navegación y notch
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        setSupportActionBar(findViewById(R.id.toolbar))

        val recycler = findViewById<RecyclerView>(R.id.recycler_citas)
        recycler.layoutManager = GridLayoutManager(this, resources.getInteger(R.integer.columnas))
        adapter = CitaAdapter(datosDemo(), ::alClickItem, ::alClickLargoItem, ::mostrarPopup)
        recycler.adapter = adapter
    }

    // ---------- MENÚ 1 (de clase): opciones ----------
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.li_perfil -> { mostrarMensaje(getString(R.string.menu_perfil)); true }
            R.id.li_cita -> { mostrarMensaje(getString(R.string.menu_cita)); true }
            R.id.li_acerca -> { mostrarMensaje(getString(R.string.menu_acerca)); true }
            R.id.li_alerta -> { mostrarMensaje(getString(R.string.menu_alerta)); true }
            R.id.li_salir -> { mostrarMensaje(getString(R.string.menu_salir)); true }
            else -> super.onOptionsItemSelected(item)
        }
    }

    // ---------- MENÚ 2 (nuevo): emergente ----------
    private fun mostrarPopup(vista: View, cita: Cita) {
        PopupMenu(this, vista).apply {
            inflate(R.menu.menu_popup_cita)
            setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.pop_reprogramar -> { mostrarMensaje("Reprogramar: ${cita.titulo}"); true }
                    R.id.pop_compartir -> { compartir("${cita.titulo} - ${cita.fecha}"); true }
                    R.id.pop_cancelar -> { adapter.eliminar(cita); true }
                    else -> false
                }
            }
            show()
        }
    }

    // ---------- MENÚ 3 (nuevo): contextual (ActionMode) ----------
    private fun alClickItem(cita: Cita) {
        if (actionMode != null) alternarSeleccion(cita)
        else mostrarMensaje(cita.titulo)
    }

    private fun alClickLargoItem(cita: Cita) {
        if (actionMode == null) actionMode = startSupportActionMode(actionModeCallback)
        alternarSeleccion(cita)
    }

    private fun alternarSeleccion(cita: Cita) {
        adapter.alternar(cita.id)
        val n = adapter.cantidadSeleccionadas()
        if (n == 0) actionMode?.finish()
        else actionMode?.title = getString(R.string.seleccionadas, n)
    }

    private val actionModeCallback = object : ActionMode.Callback {
        override fun onCreateActionMode(mode: ActionMode, menu: Menu): Boolean {
            mode.menuInflater.inflate(R.menu.menu_contextual, menu)
            return true
        }

        override fun onPrepareActionMode(mode: ActionMode, menu: Menu) = false

        override fun onActionItemClicked(mode: ActionMode, item: MenuItem): Boolean {
            return when (item.itemId) {
                R.id.ctx_compartir -> { compartir(adapter.textoSeleccionadas()); mode.finish(); true }
                R.id.ctx_eliminar -> { adapter.eliminarSeleccionadas(); mode.finish(); true }
                else -> false
            }
        }

        override fun onDestroyActionMode(mode: ActionMode) {
            adapter.limpiarSeleccion()
            actionMode = null
        }
    }

    // ---------- utilidades ----------
    private fun compartir(texto: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, texto)
        }
        startActivity(Intent.createChooser(intent, getString(R.string.compartir)))
    }

    private fun mostrarMensaje(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }

    private fun datosDemo() = mutableListOf(
        Cita(1, "Control general", "Lun 14 dic · 09:00"),
        Cita(2, "Odontología", "Mar 15 dic · 11:30"),
        Cita(3, "Examen de laboratorio", "Mié 16 dic · 08:00"),
        Cita(4, "Cardiología", "Jue 17 dic · 15:00"),
        Cita(5, "Vacunación", "Vie 18 dic · 10:15"),
        Cita(6, "Nutrición", "Sáb 19 dic · 09:45")
    )
}