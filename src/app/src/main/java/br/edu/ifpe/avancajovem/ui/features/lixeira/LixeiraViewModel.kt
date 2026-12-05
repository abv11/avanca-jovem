package br.edu.ifpe.avancajovem.ui.features.lixeira

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import br.edu.ifpe.avancajovem.data.repository.AvancaJovemRepository
import br.edu.ifpe.avancajovem.model.Meta
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LixeiraUiState(
    val metas: List<Meta> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class LixeiraViewModel(private val repository: AvancaJovemRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(LixeiraUiState())
    val uiState: StateFlow<LixeiraUiState> = _uiState.asStateFlow()

    init {
        loadLixeira()
    }

    private fun loadLixeira() {
        viewModelScope.launch {
            repository.metasLixeiraFlow.collect { metas ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        metas = metas
                    )
                }
            }
        }
    }

    fun restaurarMeta(metaId: Long) {
        viewModelScope.launch {
            repository.restaurarMeta(metaId)
                .onFailure { e ->
                    _uiState.update {
                        it.copy(errorMessage = e.localizedMessage ?: "Não foi possível restaurar a meta.")
                    }
                }
        }
    }

    fun excluirPermanentemente(metaId: Long) {
        viewModelScope.launch {
            repository.deleteMetaPermanente(metaId)
                .onFailure { e ->
                    _uiState.update {
                        it.copy(errorMessage = e.localizedMessage ?: "Não foi possível excluir a meta.")
                    }
                }
        }
    }

    fun esvaziarLixeira() {
        viewModelScope.launch {
            repository.emptyTrash()
                .onFailure { e ->
                    _uiState.update {
                        it.copy(errorMessage = e.localizedMessage ?: "Não foi possível esvaziar a lixeira.")
                    }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    class Factory(private val repository: AvancaJovemRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LixeiraViewModel(repository) as T
        }
    }
}
