package com.example.appmastermartini_grupo5.repository

import com.example.appmastermartini_grupo5.data.local.RecetaPersonalDao
import com.example.appmastermartini_grupo5.data.model.RecetaPersonal
import kotlinx.coroutines.flow.Flow

class RecetaPersonalRepository(private val dao: RecetaPersonalDao) {

    fun obtenerTodas(): Flow<List<RecetaPersonal>> = dao.obtenerTodas()

    suspend fun obtenerPorId(id: Int): RecetaPersonal? = dao.obtenerPorId(id)

    suspend fun insertar(receta: RecetaPersonal) = dao.insertar(receta)

    suspend fun actualizar(receta: RecetaPersonal) = dao.actualizar(receta)

    suspend fun eliminar(receta: RecetaPersonal) = dao.eliminar(receta)

    suspend fun alternarFavorita(receta: RecetaPersonal) {
        dao.actualizar(receta.copy(favorita = !receta.favorita))
    }
}
