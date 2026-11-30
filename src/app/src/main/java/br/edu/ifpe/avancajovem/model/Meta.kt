package br.edu.ifpe.avancajovem.model

data class Meta(
    val id: Long = 0L,
    val titulo: String,
    val descricao: String = "",
    val pontos: Int,
    val concluida: Boolean = false,
    val recompensa: String = "",
    val favorita: Boolean = false,
    val prioridade: PrioridadeMeta = PrioridadeMeta.MEDIA,
    val categoria: String = "Geral",
    val prazo: Long? = null,
    val dataCriacao: Long = System.currentTimeMillis(),
    val dataConclusao: Long? = null,
    val arquivada: Boolean = false,
    val excluida: Boolean = false,
    val dataExclusao: Long? = null,
    val subtarefas: List<Subtarefa> = emptyList()
) {
    val atrasada: Boolean
        get() = !concluida && prazo != null && prazo < System.currentTimeMillis()

    val progressoPercentual: Int
        get() {
            if (subtarefas.isEmpty()) {
                return if (concluida) 100 else 0
            }
            val concluidasCount = subtarefas.count { it.concluida }
            return (concluidasCount * 100) / subtarefas.size
        }
}
