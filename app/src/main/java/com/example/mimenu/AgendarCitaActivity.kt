package com.example.mimenu

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class AgendarCitaActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_MOTIVO = "extra_motivo"
        const val EXTRA_ESPECIALIDAD = "extra_especialidad"
        const val EXTRA_FECHA = "extra_fecha"
        const val EXTRA_HORA = "extra_hora"

        private const val STATE_FECHA = "state_fecha"
        private const val STATE_HORA = "state_hora"
    }

    private var fechaSeleccionada: LocalDate? = null
    private var horaSeleccionada: LocalTime? = null

    private lateinit var tilMotivo: TextInputLayout
    private lateinit var etMotivo: TextInputEditText
    private lateinit var tilEspecialidad: TextInputLayout
    private lateinit var etEspecialidad: MaterialAutoCompleteTextView
    private lateinit var tilFecha: TextInputLayout
    private lateinit var etFecha: TextInputEditText
    private lateinit var tilHora: TextInputLayout
    private lateinit var etHora: TextInputEditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_agendar_cita)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.agendar_root)) { v, insets ->
            val b = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.displayCutout() or
                        WindowInsetsCompat.Type.ime()
            )
            v.setPadding(b.left, b.top, b.right, b.bottom)
            insets
        }

        findViewById<MaterialToolbar>(R.id.toolbar_agendar).setNavigationOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }

        tilMotivo = findViewById(R.id.til_motivo)
        etMotivo = findViewById(R.id.et_motivo)
        tilEspecialidad = findViewById(R.id.til_especialidad)
        etEspecialidad = findViewById(R.id.et_especialidad)
        tilFecha = findViewById(R.id.til_fecha)
        etFecha = findViewById(R.id.et_fecha)
        tilHora = findViewById(R.id.til_hora)
        etHora = findViewById(R.id.et_hora)

        savedInstanceState?.let { state ->
            state.getString(STATE_FECHA)?.let { fechaSeleccionada = LocalDate.parse(it) }
            state.getString(STATE_HORA)?.let { horaSeleccionada = LocalTime.parse(it) }
        }

        val especialidades = resources.getStringArray(R.array.especialidades_sugeridas)
        etEspecialidad.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, especialidades)
        )

        etMotivo.doAfterTextChanged { tilMotivo.error = null }
        etEspecialidad.doAfterTextChanged { tilEspecialidad.error = null }
        etFecha.doAfterTextChanged { tilFecha.error = null }
        etHora.doAfterTextChanged { tilHora.error = null }

        etFecha.setOnClickListener { mostrarSelectorFecha() }
        etHora.setOnClickListener { mostrarSelectorHora() }

        findViewById<MaterialButton>(R.id.btn_cancelar).setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }
        findViewById<MaterialButton>(R.id.btn_guardar).setOnClickListener {
            guardarCita()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        fechaSeleccionada?.let { outState.putString(STATE_FECHA, it.toString()) }
        horaSeleccionada?.let { outState.putString(STATE_HORA, it.toString()) }
    }

    private fun mostrarSelectorFecha() {
        val base = fechaSeleccionada ?: LocalDate.now()
        val dialog = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val fecha = LocalDate.of(year, month + 1, dayOfMonth)
                fechaSeleccionada = fecha
                etFecha.setText(formatearFecha(fecha))
                tilFecha.error = null
            },
            base.year,
            base.monthValue - 1,
            base.dayOfMonth
        )
        dialog.datePicker.minDate = System.currentTimeMillis() - 1000
        dialog.show()
    }

    private fun mostrarSelectorHora() {
        val base = horaSeleccionada ?: LocalTime.of(9, 0)
        TimePickerDialog(
            this,
            { _, hourOfDay, minute ->
                val hora = LocalTime.of(hourOfDay, minute)
                horaSeleccionada = hora
                etHora.setText(formatearHora(hora))
                tilHora.error = null
            },
            base.hour,
            base.minute,
            true
        ).show()
    }

    private fun guardarCita() {
        val motivo = etMotivo.text?.toString()?.trim().orEmpty()
        val especialidad = etEspecialidad.text?.toString()?.trim().orEmpty()
        val fecha = etFecha.text?.toString()?.trim().orEmpty()
        val hora = etHora.text?.toString()?.trim().orEmpty()

        var primerCampoInvalido: TextInputLayout? = null

        if (motivo.isEmpty()) {
            tilMotivo.error = getString(R.string.error_motivo)
            primerCampoInvalido = tilMotivo
        } else {
            tilMotivo.error = null
        }

        if (especialidad.isEmpty()) {
            tilEspecialidad.error = getString(R.string.error_especialidad)
            if (primerCampoInvalido == null) primerCampoInvalido = tilEspecialidad
        } else {
            tilEspecialidad.error = null
        }

        if (fecha.isEmpty()) {
            tilFecha.error = getString(R.string.error_fecha)
            if (primerCampoInvalido == null) primerCampoInvalido = tilFecha
        } else {
            tilFecha.error = null
        }

        if (hora.isEmpty()) {
            tilHora.error = getString(R.string.error_hora)
            if (primerCampoInvalido == null) primerCampoInvalido = tilHora
        } else {
            tilHora.error = null
        }

        if (primerCampoInvalido != null) {
            primerCampoInvalido.requestFocus()
            return
        }

        val resultado = Intent().apply {
            putExtra(EXTRA_MOTIVO, motivo)
            putExtra(EXTRA_ESPECIALIDAD, especialidad)
            putExtra(EXTRA_FECHA, fecha)
            putExtra(EXTRA_HORA, hora)
        }
        setResult(RESULT_OK, resultado)
        finish()
    }

    private fun formatearFecha(fecha: LocalDate): String {
        val locale = Locale.forLanguageTag("es-ES")
        val texto = fecha.format(DateTimeFormatter.ofPattern("EEE d MMM", locale))
            .replace(".", "")
            .trim()
        return texto.replaceFirstChar { it.titlecase(locale) }
    }

    private fun formatearHora(hora: LocalTime): String =
        hora.format(DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()))
}
