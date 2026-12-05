package br.edu.ifpe.avancajovem.ui.features.meta

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import br.edu.ifpe.avancajovem.data.repository.AvancaJovemRepository
import br.edu.ifpe.avancajovem.model.Meta
import br.edu.ifpe.avancajovem.model.PrioridadeMeta
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetalheMetaUiState(
    val metaId: Long = 0L,
    val meta: Meta? = null,
    val isLoading: Boolean = true,
    val isCompleting: Boolean = false,
    val showCelebration: Boolean = false,
    val pontosGanhos: Int = 0,
    val novaSubtarefaText: String = "",
    val errorMessage: String? = null,
    val isDeleted: Boolean = false,
    val duplicatedMetaId: Long? = null
)

class DetalheMetaViewModel(
    private val metaId: Long,
    private val repository: AvancaJovemRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetalheMetaUiState(metaId = metaId))
    val uiState: StateFlow<DetalheMetaUiState> = _uiState.asStateFlow()

    init {
        loadMeta()
    }

    private fun loadMeta() {
        viewModelScope.launch {
            repository.getMetaByIdFlow(metaId).collect { meta ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        meta = meta,
                        errorMessage = if (meta == null) "Meta não encontrada." else null
                    )
                }
            }
        }
    }

    fun alternarConclusaoMeta(onMetaConcluidaComRecompensa: (String) -> Unit = {}) {
        val currentMeta = _uiState.value.meta ?: return

        _uiState.update { it.copy(isCompleting = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                val result = repository.alternarConclusaoMeta(metaId)
                result.fold(
                    onSuccess = { novoEstado ->
                        _uiState.update {
                            it.copy(
                                isCompleting = false,
                                showCelebration = novoEstado,
                                pontosGanhos = currentMeta.pontos
                            )
                        }
                        if (novoEstado) {
                            onMetaConcluidaComRecompensa(currentMeta.recompensa)
                        }
                    },
                    onFailure = { e ->
                        _uiState.update {
                            it.copy(
                                isCompleting = false,
                                errorMessage = e.localizedMessage ?: "Não foi possível atualizar sua meta. Tente novamente."
                            )
                        }
                    }
                )
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isCompleting = false,
                        errorMessage = e.localizedMessage ?: "Não foi possível atualizar sua meta. Tente novamente."
                    )
                }
            }
        }
    }

    fun concluirMeta() {
        alternarConclusaoMeta()
    }

    fun toggleFavorita() {
        viewModelScope.launch {
            repository.toggleFavorita(metaId)
        }
    }

    fun arquivarMeta(arquivar: Boolean) {
        viewModelScope.launch {
            repository.arquivarMeta(metaId, arquivar)
        }
    }

    fun duplicarMeta(onSuccess: (Long) -> Unit = {}) {
        viewModelScope.launch {
            repository.duplicarMeta(metaId)
                .onSuccess { newId ->
                    _uiState.update { it.copy(duplicatedMetaId = newId) }
                    onSuccess(newId)
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(errorMessage = e.localizedMessage ?: "Não foi possível duplicar a meta.")
                    }
                }
        }
    }

    fun onNovaSubtarefaTextChange(text: String) {
        _uiState.update { it.copy(novaSubtarefaText = text) }
    }

    fun adicionarSubtarefa() {
        val text = _uiState.value.novaSubtarefaText.trim()
        if (text.isEmpty()) return

        viewModelScope.launch {
            repository.adicionarSubtarefa(metaId, text)
                .onSuccess {
                    _uiState.update { it.copy(novaSubtarefaText = "") }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(errorMessage = e.localizedMessage ?: "Não foi possível adicionar subtarefa.")
                    }
                }
        }
    }

    fun alternarSubtarefa(subtarefaId: Long) {
        viewModelScope.launch {
            repository.alternarSubtarefa(subtarefaId, metaId)
                .onFailure { e ->
                    _uiState.update {
                        it.copy(errorMessage = e.localizedMessage ?: "Não foi possível atualizar subtarefa.")
                    }
                }
        }
    }

    fun removerSubtarefa(subtarefaId: Long) {
        viewModelScope.launch {
            repository.deleteSubtarefa(subtarefaId, metaId)
                .onFailure { e ->
                    _uiState.update {
                        it.copy(errorMessage = e.localizedMessage ?: "Não foi possível remover subtarefa.")
                    }
                }
        }
    }

    fun dismissCelebration() {
        _uiState.update { it.copy(showCelebration = false) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun deleteMeta() {
        viewModelScope.launch {
            try {
                val result = repository.softDeleteMeta(metaId)
                result.fold(
                    onSuccess = {
                        _uiState.update { it.copy(isDeleted = true) }
                    },
                    onFailure = { e ->
                        _uiState.update {
                            it.copy(errorMessage = e.localizedMessage ?: "Não foi possível excluir a meta.")
                        }
                    }
                )
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = e.localizedMessage ?: "Não foi possível excluir a meta.")
                }
            }
        }
    }

    fun atualizarMeta(
        titulo: String,
        descricao: String,
        pontos: Int,
        recompensa: String = "",
        prioridade: PrioridadeMeta = PrioridadeMeta.MEDIA,
        categoria: String = "Geral",
        prazo: Long? = null
    ) {
        viewModelScope.launch {
            try {
                val result = repository.atualizarMeta(metaId, titulo, descricao, pontos, recompensa, prioridade, categoria, prazo)
                result.onFailure { e ->
                    _uiState.update {
                        it.copy(errorMessage = e.localizedMessage ?: "Não foi possível atualizar a meta.")
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = e.localizedMessage ?: "Não foi possível atualizar a meta.")
                }
            }
        }
    }

    class Factory(
        private val metaId: Long,
        private val repository: AvancaJovemRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DetalheMetaViewModel(metaId, repository) as T
        }
    }
}
