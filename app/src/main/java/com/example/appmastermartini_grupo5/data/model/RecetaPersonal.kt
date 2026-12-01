package com.example.appmastermartini_grupo5.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recetas_personales")
data class RecetaPersonal(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val categoria: String,
    val ingredientes: String,
    val preparacion: String,
    val porciones: Int,
    val favorita: Boolean = false
)
