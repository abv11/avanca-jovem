package br.edu.ifpe.avancajovem.ui.features.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import br.edu.ifpe.avancajovem.data.repository.AvancaJovemRepository
import br.edu.ifpe.avancajovem.model.Meta
import br.edu.ifpe.avancajovem.model.PrioridadeMeta
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

class HomeViewModel(private val repository: AvancaJovemRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Carregando)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val searchQuery = MutableStateFlow("")
    private val filtroSituacao = MutableStateFlow(FiltroSituacao.TODAS)
    private val filtroPrioridade = MutableStateFlow<PrioridadeMeta?>(null)
    private val filtroCategoria = MutableStateFlow<String?>(null)
    private val apenasFavoritas = MutableStateFlow(false)
    private val ordenacao = MutableStateFlow(OrdenacaoMeta.DATA_CRIACAO_DESC)

    private val lastDeletedMetaId = MutableStateFlow<Long?>(null)
    private val lastDeletedMetaTitulo = MutableStateFlow<String?>(null)

    private var loadJob: Job? = null

    private data class BasicFilters(
        val query: String,
        val sit: FiltroSituacao,
        val prio: PrioridadeMeta?,
        val cat: String?,
        val fav: Boolean
    )

    private data class CombinedFilters(
        val query: String,
        val sit: FiltroSituacao,
        val prio: PrioridadeMeta?,
        val cat: String?,
        val fav: Boolean,
        val ord: OrdenacaoMeta,
        val undoId: Long?,
        val undoTitle: String?
    )

    private val filtersFlow = combine(
        searchQuery,
        filtroSituacao,
        filtroPrioridade,
        filtroCategoria,
        apenasFavoritas
    ) { query, sit, prio, cat, fav ->
        BasicFilters(query, sit, prio, cat, fav)
    }.combine(
        combine(ordenacao, lastDeletedMetaId, lastDeletedMetaTitulo) { ord, id, title ->
            Triple(ord, id, title)
        }
    ) { f, (ord, id, title) ->
        CombinedFilters(f.query, f.sit, f.prio, f.cat, f.fav, ord, id, title)
    }

    init {
        carregar()
    }

    fun carregar() {
        loadJob?.cancel()

        loadJob = viewModelScope.launch {
            _uiState.value = UiState.Carregando

            try {
                combine(
                    repository.estudanteFlow,
                    repository.metasFlow,
                    repository.metasArquivadasFlow,
                    repository.metasLixeiraFlow,
                    filtersFlow
                ) { estudante, allActiveMetas, arquivadasMetas, lixeiraMetas, filters ->

                    val totalMetasAtivas = allActiveMetas.size
                    val totalConcluidas = allActiveMetas.count { it.concluida }
                    val lixeiraCount = lixeiraMetas.size
                    val arquivadasCount = arquivadasMetas.size

                    val categoriasDisponiveis = allActiveMetas.map { it.categoria }.distinct().sorted()

                    // Apply filters
                    var filtered = allActiveMetas.filter { meta ->
                        val matchesQuery = filters.query.isBlank() ||
                                meta.titulo.contains(filters.query, ignoreCase = true) ||
                                meta.descricao.contains(filters.query, ignoreCase = true)

                        val matchesSituacao = when (filters.sit) {
                            FiltroSituacao.TODAS -> true
                            FiltroSituacao.EM_ANDAMENTO -> !meta.concluida
                            FiltroSituacao.CONCLUIDAS -> meta.concluida
                            FiltroSituacao.ATRASADAS -> meta.atrasada
                        }

                        val matchesPrioridade = filters.prio == null || meta.prioridade == filters.prio

                        val matchesCategoria = filters.cat == null || meta.categoria.equals(filters.cat, ignoreCase = true)

                        val matchesFavoritas = !filters.fav || meta.favorita

                        matchesQuery && matchesSituacao && matchesPrioridade && matchesCategoria && matchesFavoritas
                    }

                    // Apply sort
                    filtered = when (filters.ord) {
                        OrdenacaoMeta.DATA_CRIACAO_DESC -> filtered.sortedByDescending { it.dataCriacao }
                        OrdenacaoMeta.DATA_CRIACAO_ASC -> filtered.sortedBy { it.dataCriacao }
                        OrdenacaoMeta.PRAZO_ASC -> filtered.sortedWith(compareBy<Meta> { it.prazo == null }.thenBy { it.prazo })
                        OrdenacaoMeta.PRIORIDADE_DESC -> filtered.sortedByDescending { it.prioridade.ordinal }
                        OrdenacaoMeta.PONTUACAO_DESC -> filtered.sortedByDescending { it.pontos }
                        OrdenacaoMeta.PONTUACAO_ASC -> filtered.sortedBy { it.pontos }
                    }

                    if (allActiveMetas.isEmpty() && arquivadasCount == 0 && lixeiraCount == 0) {
                        UiState.Vazio
                    } else {
                        UiState.Sucesso(
                            estudante = estudante,
                            metas = filtered,
                            totalMetasAtivas = totalMetasAtivas,
                            totalConcluidas = totalConcluidas,
                            lixeiraCount = lixeiraCount,
                            arquivadasCount = arquivadasCount,
                            categoriasDisponiveis = categoriasDisponiveis,
                            searchQuery = filters.query,
                            filtroSituacao = filters.sit,
                            filtroPrioridade = filters.prio,
                            filtroCategoria = filters.cat,
                            apenasFavoritas = filters.fav,
                            ordenacao = filters.ord,
                            lastDeletedMetaId = filters.undoId,
                            lastDeletedMetaTitulo = filters.undoTitle
                        )
                    }
                }.collect { state ->
                    _uiState.value = state
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                _uiState.value = UiState.Erro(
                    "Sem conexão ou falha ao ler os dados. Verifique a internet e tente novamente."
                )
            } catch (e: Exception) {
                _uiState.value = UiState.Erro(
                    "Não foi possível carregar suas metas. Tente novamente."
                )
            }
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        searchQuery.value = newQuery
    }

    fun onFiltroSituacaoChange(situacao: FiltroSituacao) {
        filtroSituacao.value = situacao
    }

    fun onFiltroPrioridadeChange(prioridade: PrioridadeMeta?) {
        filtroPrioridade.value = prioridade
    }

    fun onFiltroCategoriaChange(categoria: String?) {
        filtroCategoria.value = categoria
    }

    fun onToggleApenasFavoritas() {
        apenasFavoritas.value = !apenasFavoritas.value
    }

    fun onOrdenacaoChange(novaOrdenacao: OrdenacaoMeta) {
        ordenacao.value = novaOrdenacao
    }

    fun deleteMeta(meta: Meta) {
        viewModelScope.launch {
            repository.softDeleteMeta(meta.id)
                .onSuccess {
                    lastDeletedMetaId.value = meta.id
                    lastDeletedMetaTitulo.value = meta.titulo
                }
                .onFailure {
                    _uiState.update {
                        UiState.Erro("Não foi possível excluir a meta. Tente novamente.")
                    }
                }
        }
    }

    fun desfazerExclusao() {
        val metaId = lastDeletedMetaId.value ?: return
        viewModelScope.launch {
            repository.restaurarMeta(metaId)
                .onSuccess {
                    lastDeletedMetaId.value = null
                    lastDeletedMetaTitulo.value = null
                }
                .onFailure {
                    _uiState.update {
                        UiState.Erro("Não foi possível restaurar a meta. Tente novamente.")
                    }
                }
        }
    }

    fun clearUndoState() {
        lastDeletedMetaId.value = null
        lastDeletedMetaTitulo.value = null
    }

    fun toggleFavorita(metaId: Long) {
        viewModelScope.launch {
            repository.toggleFavorita(metaId)
        }
    }

    fun duplicarMeta(metaId: Long) {
        viewModelScope.launch {
            repository.duplicarMeta(metaId)
        }
    }

    fun arquivarMeta(metaId: Long, arquivar: Boolean = true) {
        viewModelScope.launch {
            repository.arquivarMeta(metaId, arquivar)
        }
    }

    fun alternarConclusaoMeta(meta: Meta, onMetaConcluidaComRecompensa: (String) -> Unit = {}) {
        viewModelScope.launch {
            try {
                repository.alternarConclusaoMeta(meta.id)
                    .onSuccess { novoEstado ->
                        if (novoEstado) {
                            onMetaConcluidaComRecompensa(meta.recompensa)
                        }
                    }
                    .onFailure {
                        _uiState.update {
                            UiState.Erro("Não foi possível atualizar a meta. Tente novamente.")
                        }
                    }
            } catch (e: Exception) {
                _uiState.update {
                    UiState.Erro("Não foi possível atualizar a meta. Tente novamente.")
                }
            }
        }
    }

    class Factory(private val repository: AvancaJovemRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(repository) as T
        }
    }
}
