package com.example.mimenu

data class Cita(
    val id: Int,
    val titulo: String,
    val fecha: String,
    val confirmada: Boolean = false,
    val especialidad: String = ""
)
