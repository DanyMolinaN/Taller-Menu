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
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.view.ActionMode
import androidx.appcompat.widget.PopupMenu
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_USUARIO = "usuario"
    }

    private lateinit var adapter: CitaAdapter
    private lateinit var recyclerCitas: RecyclerView
    private lateinit var tvResumenCitas: TextView
    private lateinit var usuario: String
    private var actionMode: ActionMode? = null

    private val agendarCitaLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data ?: return@registerForActivityResult
            val motivo = data.getStringExtra(AgendarCitaActivity.EXTRA_MOTIVO).orEmpty()
            val especialidad = data.getStringExtra(AgendarCitaActivity.EXTRA_ESPECIALIDAD).orEmpty()
            val fecha = data.getStringExtra(AgendarCitaActivity.EXTRA_FECHA).orEmpty()
            val hora = data.getStringExtra(AgendarCitaActivity.EXTRA_HORA).orEmpty()
            if (motivo.isNotBlank() && fecha.isNotBlank() && hora.isNotBlank()) {
                val nuevaCita = Cita(
                    id = adapter.siguienteId(),
                    titulo = motivo,
                    fecha = "$fecha · $hora",
                    confirmada = false,
                    especialidad = especialidad
                )
                adapter.agregarAlInicio(nuevaCita)
                recyclerCitas.scrollToPosition(0)
                actualizarResumenCitas()
                Snackbar.make(
                    findViewById(R.id.main),
                    getString(R.string.cita_agendada_confirmacion, motivo),
                    Snackbar.LENGTH_SHORT
                ).show()
            }
        }
    }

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
        tvResumenCitas = findViewById(R.id.tv_resumen_citas)
        recyclerCitas = findViewById(R.id.recycler_citas)
        recyclerCitas.layoutManager = GridLayoutManager(this, resources.getInteger(R.integer.columnas))
        adapter = CitaAdapter(datosDemo(), ::alClickItem, ::crearMenuContextualCita, ::mostrarPopup)
        recyclerCitas.adapter = adapter
        actualizarResumenCitas()

        findViewById<ExtendedFloatingActionButton>(R.id.fab_agendar).setOnClickListener {
            abrirAgendarCita()
        }
    }

    // ================= MENÚ 1 (de clase): opciones =================
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.li_perfil -> { mostrarMensaje("${getString(R.string.menu_perfil)}: $usuario"); true }
            R.id.li_cita -> { abrirAgendarCita(); true }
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
                    R.id.pop_cancelar -> {
                        adapter.eliminar(cita)
                        actualizarResumenCitas()
                        true
                    }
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
                R.id.ctx_eliminar -> {
                    adapter.eliminarSeleccionadas()
                    actualizarResumenCitas()
                    mode.finish()
                    true
                }
                else -> false
            }
        }

        override fun onDestroyActionMode(mode: ActionMode) {
            adapter.limpiarSeleccion()
            actionMode = null
        }
    }

    // ================= utilidades =================
    private fun abrirAgendarCita() {
        agendarCitaLauncher.launch(Intent(this, AgendarCitaActivity::class.java))
    }

    private fun actualizarResumenCitas() {
        val total = adapter.itemCount
        tvResumenCitas.text = if (total == 0) {
            getString(R.string.sin_citas)
        } else {
            resources.getQuantityString(R.plurals.resumen_citas, total, total)
        }
    }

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
        Cita(1, "Control general", "Lun 14 dic · 09:00", confirmada = true, especialidad = "Medicina general"),
        Cita(2, "Limpieza dental", "Mar 15 dic · 11:30", especialidad = "Odontología"),
        Cita(3, "Examen de laboratorio", "Mié 16 dic · 08:00", especialidad = "Laboratorio"),
        Cita(4, "Evaluación cardiovascular", "Jue 17 dic · 15:00", confirmada = true, especialidad = "Cardiología"),
        Cita(5, "Aplicación de vacuna", "Vie 18 dic · 10:15", especialidad = "Vacunación"),
        Cita(6, "Plan nutricional", "Sáb 19 dic · 09:45", especialidad = "Nutrición")
    )
}