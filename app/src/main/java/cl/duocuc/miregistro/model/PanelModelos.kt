package cl.duocuc.miregistro.model

val ESTADOS = listOf("Recibido", "En evaluación", "En liquidación", "Cerrado")

fun estadosPermitidosDesde(estadoActual: String): List<String> {
    val indice = ESTADOS.indexOfFirst { it.equals(estadoActual, ignoreCase = true) }
    return if (indice == -1) ESTADOS else ESTADOS.drop(indice)
}

data class SiniestroResumen(
    val numero: String,
    val cliente: String,
    val tipo: String,
    val estado: String,
    val fecha: String,
    val estadoSolicitado: String? = null,
    val descripcion: String = "",
    val idAsegurado: Long? = null,
    val idLiquidador: Long? = null
)

data class ResumenPanel(
    val asignados: Int = 0,
    val enEvaluacion: Int = 0,
    val pendientesDocs: Int = 0,
    val cerradosMes: Int = 0
)

data class Documento(
    val nombre: String,
    val recibido: Boolean,
    val id: Long = 0L,
    val descripcion: String? = null
)

data class EvidenciaArchivo(
    val nombre: String,
    val esImagen: Boolean,
    val urlArchivo: String
)

data class DetalleSiniestro(
    val numero: String,
    val cliente: String,
    val placa: String,
    val prioridad: String,
    val estado: String,
    val comentario: String,
    val documentos: List<Documento>,
    val evidencias: List<EvidenciaArchivo> = emptyList(),
    val estadoSolicitado: String? = null,
    val tipo: String = "",
    val fecha: String = "",
    val idAsegurado: Long = 0L
)

data class PanelUiState(
    val cargando: Boolean = true,
    val resumen: ResumenPanel = ResumenPanel(),
    val siniestros: List<SiniestroResumen> = emptyList(),
    val seleccionado: DetalleSiniestro? = null,
    val mensaje: String? = null
)
