package com.example.mimenu

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        //Cargar el Menú..
        val toolbar: Toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        }
    //funcion para mostrar el menú ...
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId){
            R.id.li_perfil -> mostrarMensaje("Perfil")
            R.id.li_cita -> mostrarMensaje("Cita")
            R.id.li_acerca-> mostrarMensaje("Acerca de")
            R.id.li_alerta -> mostrarMensaje("Alerta")
            R.id.li_salir -> mostrarMensaje("Cerrar Sesión")
        }
        return super.onOptionsItemSelected(item)
    }
    //función que envía el mensaje
    private fun mostrarMensaje(mensaje: String){
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }
    //Implementar 2 menus adicionales a Git HUb


    }
