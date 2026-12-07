package cl.duocuc.miregistro.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duocuc.miregistro.data.AuthRepository
import cl.duocuc.miregistro.data.remote.UsuarioInternoResponse
import cl.duocuc.miregistro.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PanelAdminUiState(
    val nombre: String = "",
    val apellido: String = "",
    val rut: String = "",
    val correoPersonal: String = "",
    val rolSeleccionado: String = "LIQUIDADOR",
    val cargando: Boolean = false,
    val error: String? = null,
    val ultimoCreado: UsuarioInternoResponse? = null,
    val personalInterno: List<Usuario> = emptyList()
)

class PanelAdminViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _ui = MutableStateFlow(PanelAdminUiState())
    val ui: StateFlow<PanelAdminUiState> = _ui.asStateFlow()

    fun onNombreCambia(v: String) = _ui.update { it.copy(nombre = v, error = null) }
    fun onApellidoCambia(v: String) = _ui.update { it.copy(apellido = v, error = null) }
    fun onRutCambia(v: String) = _ui.update { it.copy(rut = v, error = null) }
    fun onCorreoPersonalCambia(v: String) = _ui.update { it.copy(correoPersonal = v, error = null) }
    fun onRolCambia(v: String) = _ui.update { it.copy(rolSeleccionado = v, error = null) }

    fun cargarPersonal(token: String) {
        if (token.isBlank()) return
        viewModelScope.launch {
            val liquidadores = runCatching { repository.listarUsuariosPorRol(token, "LIQUIDADOR") }.getOrDefault(emptyList())
            val analistas = runCatching { repository.listarUsuariosPorRol(token, "ANALISTA") }.getOrDefault(emptyList())
            _ui.update { it.copy(personalInterno = liquidadores + analistas) }
        }
    }

    fun crearUsuarioInterno(token: String) {
        val actual = _ui.value
        val correoTrim = actual.correoPersonal.trim()

        if (actual.nombre.isBlank() || actual.apellido.isBlank() || actual.rut.isBlank() || correoTrim.isBlank()) {
            _ui.update { it.copy(error = "Completa nombre, apellido, RUT y correo personal") }
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(correoTrim).matches()) {
            _ui.update { it.copy(error = "Ingresa un correo personal válido") }
            return
        }

        _ui.update { it.copy(cargando = true, error = null) }

        viewModelScope.launch {
            runCatching {
                repository.crearUsuarioInterno(
                    token = token,
                    nombre = actual.nombre,
                    apellido = actual.apellido,
                    rut = actual.rut,
                    rol = actual.rolSeleccionado,
                    correoPersonal = correoTrim
                )
            }.onSuccess { creado ->
                _ui.update {
                    it.copy(
                        cargando = false,
                        nombre = "",
                        apellido = "",
                        rut = "",
                        correoPersonal = "",
                        ultimoCreado = creado
                    )
                }
                cargarPersonal(token)
            }.onFailure { err ->
                _ui.update {
                    it.copy(
                        cargando = false,
                        error = err.message ?: "No se pudo crear el usuario interno"
                    )
                }
            }
        }
    }
}
