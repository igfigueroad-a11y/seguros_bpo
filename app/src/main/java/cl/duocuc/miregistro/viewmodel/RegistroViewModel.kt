package cl.duocuc.miregistro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duocuc.miregistro.data.AuthRepository
import cl.duocuc.miregistro.utils.Validaciones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RegistroViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _registroExitoso = MutableStateFlow(false)
    val registroExitoso: StateFlow<Boolean> = _registroExitoso.asStateFlow()

    private val _mensajeError = MutableStateFlow<String?>(null)
    val mensajeError: StateFlow<String?> = _mensajeError.asStateFlow()

    fun registrar(
        nombre: String,
        rut: String,
        correo: String,
        contrasena: String,
        confirmarContrasena: String = contrasena,
        preg1: String,
        resp1: String,
        preg2: String,
        resp2: String,
        preg3: String,
        resp3: String
    ) {
        val errorValidacion = Validaciones.validarRegistro(
            nombre = nombre,
            rut = rut,
            correo = correo,
            contrasena = contrasena,
            confirmarContrasena = confirmarContrasena,
            preg1 = preg1,
            resp1 = resp1,
            preg2 = preg2,
            resp2 = resp2,
            preg3 = preg3,
            resp3 = resp3
        )
        if (errorValidacion != null) {
            _mensajeError.value = errorValidacion
            return
        }

        viewModelScope.launch {
            runCatching {
                repository.registrar(nombre, rut, correo, contrasena, resp1, resp2, resp3)
            }.onSuccess {
                _registroExitoso.value = true
                _mensajeError.value = null
            }.onFailure { error ->
                _mensajeError.value = error.message ?: "No se pudo completar el registro"
            }
        }
    }

    fun limpiarEstado() {
        _registroExitoso.value = false
        _mensajeError.value = null
    }
}
