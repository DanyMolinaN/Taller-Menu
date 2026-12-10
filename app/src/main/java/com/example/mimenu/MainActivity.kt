package com.example.mimenu

import android.content.Intent
import android.os.Bundle
import android.view.ContextMenu
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.view.ActionMode
import androidx.appcompat.widget.PopupMenu
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_USUARIO = "usuario"
    }

    private lateinit var adapter: CitaAdapter
    private lateinit var usuario: String
    private var actionMode: ActionMode? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        setSupportActionBar(findViewById(R.id.toolbar))

        // Bienvenida
        usuario = intent.getStringExtra(EXTRA_USUARIO) ?: getString(R.string.invitado)
        val tvBienvenida = findViewById<TextView>(R.id.tv_bienvenida)
        tvBienvenida.text = getString(R.string.bienvenida, usuario)
        registerForContextMenu(tvBienvenida) // menú contextual flotante del usuario
        if (savedInstanceState == null) {
            Snackbar.make(
                findViewById(R.id.main),
                getString(R.string.bienvenida, usuario),
                Snackbar.LENGTH_SHORT
            ).show()
        }

        // Lista de citas
        val recycler = findViewById<RecyclerView>(R.id.recycler_citas)
        recycler.layoutManager = GridLayoutManager(this, resources.getInteger(R.integer.columnas))
        adapter = CitaAdapter(datosDemo(), ::alClickItem, ::crearMenuContextualCita, ::mostrarPopup)
        recycler.adapter = adapter
    }

    // ================= MENÚ 1 (de clase): opciones =================
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.li_perfil -> { mostrarMensaje("${getString(R.string.menu_perfil)}: $usuario"); true }
            R.id.li_cita -> { mostrarMensaje(getString(R.string.menu_cita)); true }
            R.id.li_acerca -> { mostrarMensaje(getString(R.string.menu_acerca)); true }
            R.id.li_alerta -> { mostrarMensaje(getString(R.string.menu_alerta)); true }
            R.id.li_salir -> { cerrarSesion(); true }
            else -> super.onOptionsItemSelected(item)
        }
    }

    // ================= MENÚ 2: emergente =================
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

    // ================= MENÚ 3a: contextual flotante (según el contexto) =================
    // (1) Sobre una cita: el menú cambia según su estado
    private fun crearMenuContextualCita(menu: ContextMenu, cita: Cita) {
        if (actionMode != null) return // en modo selección no se muestra
        menu.setHeaderTitle(cita.titulo)
        menuInflater.inflate(R.menu.menu_contexto_cita, menu)
        menu.findItem(R.id.cm_confirmar).isVisible = !cita.confirmada
        menu.findItem(R.id.cm_pendiente).isVisible = cita.confirmada
        for (i in 0 until menu.size()) {
            menu.getItem(i).setOnMenuItemClickListener { alElegirContextualCita(it, cita) }
        }
    }

    private fun alElegirContextualCita(item: MenuItem, cita: Cita): Boolean {
        return when (item.itemId) {
            R.id.cm_confirmar -> { adapter.cambiarEstado(cita, true); true }
            R.id.cm_pendiente -> { adapter.cambiarEstado(cita, false); true }
            R.id.cm_reprogramar -> { mostrarMensaje("Reprogramar: ${cita.titulo}"); true }
            R.id.cm_seleccionar -> { iniciarSeleccion(cita); true }
            else -> false
        }
    }

    // (2) Sobre el mensaje de bienvenida: otro menú distinto
    override fun onCreateContextMenu(
        menu: ContextMenu, v: View, menuInfo: ContextMenu.ContextMenuInfo?
    ) {
        super.onCreateContextMenu(menu, v, menuInfo)
        if (v.id == R.id.tv_bienvenida) {
            menu.setHeaderTitle(usuario)
            menuInflater.inflate(R.menu.menu_contexto_usuario, menu)
        }
    }

    override fun onContextItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.cu_perfil -> { mostrarMensaje("${getString(R.string.menu_perfil)}: $usuario"); true }
            R.id.cu_cambiar, R.id.cu_salir -> { cerrarSesion(); true }
            else -> super.onContextItemSelected(item)
        }
    }

    // ================= MENÚ 3b: barra contextual (ActionMode) =================
    private fun alClickItem(cita: Cita) {
        if (actionMode != null) alternarSeleccion(cita)
        else mostrarMensaje(cita.titulo)
    }

    private fun iniciarSeleccion(cita: Cita) {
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

    // ================= utilidades =================
    private fun cerrarSesion() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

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
        Cita(1, "Control general", "Lun 14 dic · 09:00", confirmada = true),
        Cita(2, "Odontología", "Mar 15 dic · 11:30"),
        Cita(3, "Examen de laboratorio", "Mié 16 dic · 08:00"),
        Cita(4, "Cardiología", "Jue 17 dic · 15:00", confirmada = true),
        Cita(5, "Vacunación", "Vie 18 dic · 10:15"),
        Cita(6, "Nutrición", "Sáb 19 dic · 09:45")
    )
}