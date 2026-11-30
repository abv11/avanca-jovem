package br.edu.ifpe.avancajovem.model

data class Subtarefa(
    val id: Long = 0L,
    val metaId: Long = 0L,
    val titulo: String,
    val concluida: Boolean = false
)
