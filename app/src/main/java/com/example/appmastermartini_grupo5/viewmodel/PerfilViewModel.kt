package com.example.appmastermartini_grupo5.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmastermartini_grupo5.data.local.EstadoDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class PerfilViewModel(application: Application) : AndroidViewModel(application) {

    private val dataStore = EstadoDataStore(application)

    val imagenUri: StateFlow<Uri?> = dataStore.fotoPerfilFlow
        .map { ruta ->
            val archivo = File(ruta)
            if (ruta.isNotBlank() && archivo.exists()) Uri.fromFile(archivo) else null
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    fun actualizarImagenGaleria(uri: Uri?) {
        if (uri != null) {
            guardarImagen(uri)
        }
    }

    fun actualizarImagenCamara(uri: Uri?, exito: Boolean) {
        if (exito && uri != null) {
            guardarImagen(uri)
        }
    }

    fun quitarImagen() {
        viewModelScope.launch {
            borrarFotoAnterior()
            dataStore.guardarFotoPerfil("")
            _mensaje.value = "Foto eliminada"
        }
    }

    fun mostrarMensaje(texto: String) {
        _mensaje.value = texto
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }

    private fun guardarImagen(uri: Uri) {
        viewModelScope.launch {
            try {
                val nuevaRuta = withContext(Dispatchers.IO) { copiarImagen(uri) }
                borrarFotoAnterior()
                dataStore.guardarFotoPerfil(nuevaRuta)
                _mensaje.value = "Foto de perfil guardada"
            } catch (e: Exception) {
                _mensaje.value = "No se pudo guardar la imagen"
            }
        }
    }

    private fun copiarImagen(uri: Uri): String {
        val app = getApplication<Application>()
        val destino = File(app.filesDir, "foto_perfil_${System.currentTimeMillis()}.jpg")
        val entrada = app.contentResolver.openInputStream(uri)
            ?: throw IllegalStateException("No se pudo abrir la imagen")
        entrada.use { origen ->
            destino.outputStream().use { salida -> origen.copyTo(salida) }
        }
        return destino.absolutePath
    }

    private suspend fun borrarFotoAnterior() {
        val rutaAnterior = dataStore.fotoPerfilFlow.first()
        if (rutaAnterior.isNotBlank()) {
            withContext(Dispatchers.IO) { File(rutaAnterior).delete() }
        }
    }
}
