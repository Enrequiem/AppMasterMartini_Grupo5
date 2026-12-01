package com.example.appmastermartini_grupo5.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.appmastermartini_grupo5.data.model.RecetaPersonal
import kotlinx.coroutines.flow.Flow

@Dao
interface RecetaPersonalDao {

    @Query("SELECT * FROM recetas_personales ORDER BY favorita DESC, id DESC")
    fun obtenerTodas(): Flow<List<RecetaPersonal>>

    @Query("SELECT * FROM recetas_personales WHERE id = :id")
    suspend fun obtenerPorId(id: Int): RecetaPersonal?

    @Insert
    suspend fun insertar(receta: RecetaPersonal)

    @Update
    suspend fun actualizar(receta: RecetaPersonal)

    @Delete
    suspend fun eliminar(receta: RecetaPersonal)
}
