package com.example.mimenu

import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        // Barras del sistema, notch y teclado
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.login_root)) { v, insets ->
            val b = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.displayCutout() or
                        WindowInsetsCompat.Type.ime()
            )
            v.setPadding(b.left, b.top, b.right, b.bottom)
            insets
        }

        val til = findViewById<TextInputLayout>(R.id.til_usuario)
        val et = findViewById<TextInputEditText>(R.id.et_usuario)
        val btn = findViewById<Button>(R.id.btn_iniciar)

        fun iniciarSesion() {
            val usuario = et.text?.toString()?.trim().orEmpty()
            if (usuario.isEmpty()) {
                til.error = getString(R.string.error_usuario)
                return
            }
            til.error = null
            val intent = Intent(this, MainActivity::class.java)
                .putExtra(MainActivity.EXTRA_USUARIO, usuario)
            startActivity(intent)
            finish() // así "Atrás" no vuelve al login
        }

        btn.setOnClickListener { iniciarSesion() }
        et.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) { iniciarSesion(); true } else false
        }
    }
}