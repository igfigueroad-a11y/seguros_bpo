package cl.duocuc.miregistro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duocuc.miregistro.data.repository.LiquidadorRepository
import cl.duocuc.miregistro.model.PanelUiState
import cl.duocuc.miregistro.model.ResumenPanel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private typealias MapaPendientes = Map<String, String>

class PanelLiquidadorViewModel(
    private val repository: LiquidadorRepository = LiquidadorRepository()
) : ViewModel() {

    private var tokenActual = ""
    private val _ui = MutableStateFlow(PanelUiState())
    val ui: StateFlow<PanelUiState> = _ui.asStateFlow()

    private val _solicitudesPendientes = MutableStateFlow<MapaPendientes>(emptyMap())
    val solicitudesPendientes: StateFlow<MapaPendientes> = _solicitudesPendientes.asStateFlow()

    private val _numerosConDocsPendientes = MutableStateFlow<Set<String>>(emptySet())
    val numerosConDocsPendientes: StateFlow<Set<String>> = _numerosConDocsPendientes.asStateFlow()

    fun cargar(token: String) {
        tokenActual = token
        refrescar(null, null)
    }

    private fun refrescar(numeroSel: String?, mensaje: String?) {
        if (tokenActual.isBlank()) {
            _ui.value = _ui.value.copy(
                cargando = false,
                mensaje = "Sesión expirada. Vuelve a iniciar sesión."
            )
            return
        }
        viewModelScope.launch {
            runCatching {
                val lista = repository.listarSiniestros(tokenActual)
                val detalle = numeroSel?.let { repository.detalleSiniestro(tokenActual, it) }
                lista to detalle
            }.onSuccess { (lista, detalle) ->
                val pendientesSet = _numerosConDocsPendientes.value.toMutableSet()
                if (detalle != null) {
                    if (detalle.documentos.any { !it.recibido }) {
                        pendientesSet.add(detalle.numero)
                    } else {
                        pendientesSet.remove(detalle.numero)
                    }
                    _numerosConDocsPendientes.value = pendientesSet
                }

                val resumenCalculado = ResumenPanel(
                    asignados = lista.size,
                    enEvaluacion = lista.count { it.estado.equals("En evaluación", ignoreCase = true) },
                    pendientesDocs = pendientesSet.size,
                    cerradosMes = lista.count { it.estado.equals("Cerrado", ignoreCase = true) }
                )

                _ui.value = _ui.value.copy(
                    cargando = false,
                    resumen = resumenCalculado,
                    siniestros = lista,
                    seleccionado = detalle,
                    mensaje = mensaje
                )
            }.onFailure { error ->
                _ui.value = _ui.value.copy(
                    cargando = false,
                    mensaje = error.message ?: "Error al cargar siniestros"
                )
            }
        }
    }

    fun seleccionar(numero: String) {
        refrescar(numero, null)
    }

    fun guardarEstado(estado: String) {
        val numero = _ui.value.seleccionado?.numero ?: return
        viewModelScope.launch {
            runCatching {
                repository.cambiarEstado(tokenActual, numero, estado)
            }.onSuccess {
                refrescar(numero, "Estado actualizado a '$estado'")
            }.onFailure { error ->
                refrescar(numero, error.message ?: "No se pudo actualizar el estado")
            }
        }
    }

    fun enviarComentario(comentario: String) {
        val actual = _ui.value.seleccionado ?: return
        _ui.value = _ui.value.copy(
            seleccionado = actual.copy(comentario = comentario),
            mensaje = "Observación registrada"
        )
    }

    fun solicitarDocumento(nombre: String, mensaje: String? = null) {
        val numero = _ui.value.seleccionado?.numero ?: return
        viewModelScope.launch {
            runCatching {
                repository.solicitarDocumento(tokenActual, numero, nombre, mensaje)
            }.onSuccess {
                _numerosConDocsPendientes.value = _numerosConDocsPendientes.value + numero
                refrescar(numero, "Documento '$nombre' solicitado al asegurado")
            }.onFailure { error ->
                refrescar(numero, error.message ?: "No se pudo solicitar el documento")
            }
        }
    }

    fun eliminarDocumento(idDocumento: Long) {
        val numero = _ui.value.seleccionado?.numero ?: return
        viewModelScope.launch {
            runCatching {
                repository.eliminarDocumento(tokenActual, numero, idDocumento)
            }.onSuccess {
                refrescar(numero, "Comentario eliminado correctamente")
            }.onFailure { error ->
                refrescar(numero, error.message ?: "No se pudo eliminar el comentario")
            }
        }
    }
}