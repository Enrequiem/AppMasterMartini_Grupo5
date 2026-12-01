package com.example.appmastermartini_grupo5.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.appmastermartini_grupo5.data.model.UsuarioRegistrado
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "master_martini_prefs")

class EstadoDataStore(private val context: Context) {

    companion object {
        val MODO_PRO_KEY = booleanPreferencesKey("modo_pro_activo")
        val SESION_PRO_INICIADA_KEY = booleanPreferencesKey("sesion_pro_iniciada")
        val TEXTO_GRANDE_KEY = booleanPreferencesKey("texto_grande")
        val FOTO_PERFIL_KEY = stringPreferencesKey("foto_perfil")
        val NEGOCIO_KEY = stringPreferencesKey("usuario_negocio")
        val CONTACTO_KEY = stringPreferencesKey("usuario_contacto")
        val RUT_KEY = stringPreferencesKey("usuario_rut")
        val CORREO_KEY = stringPreferencesKey("usuario_correo")
        val PASSWORD_KEY = stringPreferencesKey("usuario_password")
        val TELEFONO_KEY = stringPreferencesKey("usuario_telefono")
        val DIRECCION_KEY = stringPreferencesKey("usuario_direccion")
        val TIPO_NEGOCIO_KEY = stringPreferencesKey("usuario_tipo_negocio")
        val TAMANO_NEGOCIO_KEY = stringPreferencesKey("usuario_tamano_negocio")
        val INTERESES_KEY = stringPreferencesKey("usuario_intereses")
        val INVITACIONES_KEY = booleanPreferencesKey("usuario_acepta_invitaciones")
        val ES_CUENTA_PRO_KEY = booleanPreferencesKey("usuario_es_cuenta_pro")
    }

    val modoProFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[MODO_PRO_KEY] ?: false
    }

    val sesionIniciadaFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[SESION_PRO_INICIADA_KEY] ?: false
    }

    val textoGrandeFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[TEXTO_GRANDE_KEY] ?: false
    }

    val fotoPerfilFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[FOTO_PERFIL_KEY] ?: ""
    }

    val usuarioRegistradoFlow: Flow<UsuarioRegistrado> = context.dataStore.data.map { preferences ->
        UsuarioRegistrado(
            nombreNegocio = preferences[NEGOCIO_KEY] ?: "",
            nombreContacto = preferences[CONTACTO_KEY] ?: "",
            rutEmpresa = preferences[RUT_KEY] ?: "",
            correo = preferences[CORREO_KEY] ?: "",
            password = preferences[PASSWORD_KEY] ?: "",
            telefono = preferences[TELEFONO_KEY] ?: "",
            direccion = preferences[DIRECCION_KEY] ?: "",
            tipoNegocio = preferences[TIPO_NEGOCIO_KEY] ?: "",
            tamanoNegocio = preferences[TAMANO_NEGOCIO_KEY] ?: "",
            intereses = (preferences[INTERESES_KEY] ?: "").split("|").filter { it.isNotBlank() },
            aceptaInvitaciones = preferences[INVITACIONES_KEY] ?: false,
            esCuentaPro = preferences[ES_CUENTA_PRO_KEY] ?: false
        )
    }

    suspend fun registrarUsuario(usuario: UsuarioRegistrado) {
        context.dataStore.edit { preferences ->
            preferences[NEGOCIO_KEY] = usuario.nombreNegocio
            preferences[CONTACTO_KEY] = usuario.nombreContacto
            preferences[RUT_KEY] = usuario.rutEmpresa
            preferences[CORREO_KEY] = usuario.correo.trim().lowercase()
            preferences[PASSWORD_KEY] = usuario.password
            preferences[TELEFONO_KEY] = usuario.telefono
            preferences[DIRECCION_KEY] = usuario.direccion
            preferences[TIPO_NEGOCIO_KEY] = usuario.tipoNegocio
            preferences[TAMANO_NEGOCIO_KEY] = usuario.tamanoNegocio
            preferences[INTERESES_KEY] = usuario.intereses.joinToString("|")
            preferences[INVITACIONES_KEY] = usuario.aceptaInvitaciones
            preferences[ES_CUENTA_PRO_KEY] = usuario.esCuentaPro
            if (!usuario.esCuentaPro) {
                preferences[MODO_PRO_KEY] = false
            }
        }
    }

    suspend fun actualizarIntereses(intereses: List<String>, aceptaInvitaciones: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[INTERESES_KEY] = intereses.joinToString("|")
            preferences[INVITACIONES_KEY] = aceptaInvitaciones
        }
    }

    suspend fun cambiarEstadoSesion(iniciada: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[SESION_PRO_INICIADA_KEY] = iniciada
            if (!iniciada) {
                preferences[MODO_PRO_KEY] = false
            }
        }
    }

    suspend fun cambiarModoPro(activo: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[MODO_PRO_KEY] = activo
        }
    }

    suspend fun cambiarTextoGrande(activo: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[TEXTO_GRANDE_KEY] = activo
        }
    }

    suspend fun guardarFotoPerfil(ruta: String) {
        context.dataStore.edit { preferences ->
            preferences[FOTO_PERFIL_KEY] = ruta
        }
    }
}
