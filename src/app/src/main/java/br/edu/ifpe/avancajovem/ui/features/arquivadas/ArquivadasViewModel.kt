package br.edu.ifpe.avancajovem.ui.features.arquivadas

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

data class ArquivadasUiState(
    val metas: List<Meta> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class ArquivadasViewModel(private val repository: AvancaJovemRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(ArquivadasUiState())
    val uiState: StateFlow<ArquivadasUiState> = _uiState.asStateFlow()

    init {
        loadArquivadas()
    }

    private fun loadArquivadas() {
        viewModelScope.launch {
            repository.metasArquivadasFlow.collect { metas ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        metas = metas
                    )
                }
            }
        }
    }

    fun desarquivarMeta(metaId: Long) {
        viewModelScope.launch {
            repository.arquivarMeta(metaId, false)
                .onFailure { e ->
                    _uiState.update {
                        it.copy(errorMessage = e.localizedMessage ?: "Não foi possível desarquivar a meta.")
                    }
                }
        }
    }

    fun moverParaLixeira(metaId: Long) {
        viewModelScope.launch {
            repository.softDeleteMeta(metaId)
                .onFailure { e ->
                    _uiState.update {
                        it.copy(errorMessage = e.localizedMessage ?: "Não foi possível excluir a meta.")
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
            return ArquivadasViewModel(repository) as T
        }
    }
}
