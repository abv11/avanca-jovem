package br.edu.ifpe.avancajovem.ui.features.home

import br.edu.ifpe.avancajovem.model.Estudante
import br.edu.ifpe.avancajovem.model.Meta
import br.edu.ifpe.avancajovem.model.PrioridadeMeta

enum class OrdenacaoMeta(val label: String) {
    DATA_CRIACAO_DESC("Mais recentes"),
    DATA_CRIACAO_ASC("Mais antigas"),
    PRAZO_ASC("Prazo mais próximo"),
    PRIORIDADE_DESC("Prioridade (Alta -> Baixa)"),
    PONTUACAO_DESC("Maior pontuação"),
    PONTUACAO_ASC("Menor pontuação")
}

enum class FiltroSituacao(val label: String) {
    TODAS("Todas"),
    EM_ANDAMENTO("Em andamento"),
    CONCLUIDAS("Concluídas"),
    ATRASADAS("Atrasadas")
}

sealed interface UiState {
    data object Carregando : UiState
    data object Vazio : UiState
    data class Erro(val mensagem: String) : UiState
    data class Sucesso(
        val estudante: Estudante = Estudante(),
        val metas: List<Meta> = emptyList(),
        val totalMetasAtivas: Int = 0,
        val totalConcluidas: Int = 0,
        val lixeiraCount: Int = 0,
        val arquivadasCount: Int = 0,
        val categoriasDisponiveis: List<String> = emptyList(),
        val searchQuery: String = "",
        val filtroSituacao: FiltroSituacao = FiltroSituacao.TODAS,
        val filtroPrioridade: PrioridadeMeta? = null,
        val filtroCategoria: String? = null,
        val apenasFavoritas: Boolean = false,
        val ordenacao: OrdenacaoMeta = OrdenacaoMeta.DATA_CRIACAO_DESC,
        val lastDeletedMetaId: Long? = null,
        val lastDeletedMetaTitulo: String? = null
    ) : UiState
}

