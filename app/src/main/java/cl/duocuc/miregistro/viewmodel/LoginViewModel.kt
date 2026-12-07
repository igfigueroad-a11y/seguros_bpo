package cl.duocuc.miregistro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duocuc.miregistro.data.AuthRepository
import cl.duocuc.miregistro.data.SesionUsuario
import cl.duocuc.miregistro.model.LoginUiState
import cl.duocuc.miregistro.utils.Validaciones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val repository: AuthRepository = AuthRepository(),
    private val onGuardarSesion: (id: Long, rolId: Long, token: String) -> Unit = { _, _, _ -> }
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onCorreoCambia(valor: String) {
        _uiState.update {
            it.copy(correo = valor, errorCorreo = null, errorGeneral = null, mensajeBloqueo = null)
        }
    }

    fun onContrasenaCambia(valor: String) {
        _uiState.update {
            it.copy(contrasena = valor, errorContrasena = null, errorGeneral = null, mensajeBloqueo = null)
        }
    }

    fun onAlternarVisibilidad() {
        _uiState.update { it.copy(contrasenaVisible = !it.contrasenaVisible) }
    }

    fun onIngresar() {
        val estado = _uiState.value
        val errorCorreo = Validaciones.validarCorreoLogin(estado.correo)
        val errorContrasena = Validaciones.validarContrasenaLogin(estado.contrasena)

        if (errorCorreo != null || errorContrasena != null) {
            _uiState.update {
                it.copy(errorCorreo = errorCorreo, errorContrasena = errorContrasena)
            }
            return
        }

        _uiState.update { it.copy(cargando = true, errorGeneral = null, mensajeBloqueo = null) }

        viewModelScope.launch {
            runCatching {
                repository.login(estado.correo, estado.contrasena)
            }.onSuccess { (token, usuario) ->
                SesionUsuario.usuarioActual = usuario
                SesionUsuario.token = token
                onGuardarSesion(usuario.id, usuario.rolId, token)
                _uiState.update { it.copy(cargando = false, usuario = usuario) }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        cargando = false,
                        mensajeBloqueo = error.message ?: "Error al iniciar sesión"
                    )
                }
            }
        }
    }

    fun onLoginConsumido() {
        _uiState.update { it.copy(usuario = null) }
    }
}
