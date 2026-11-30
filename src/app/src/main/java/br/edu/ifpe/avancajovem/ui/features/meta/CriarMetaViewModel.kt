package br.edu.ifpe.avancajovem.ui.features.meta

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import br.edu.ifpe.avancajovem.data.repository.AvancaJovemRepository
import br.edu.ifpe.avancajovem.model.PrioridadeMeta
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

data class CriarMetaUiState(
    val titulo: String = "",
    val descricao: String = "",
    val recompensa: String = "",
    val categoria: String = "Estudos",
    val prioridade: PrioridadeMeta = PrioridadeMeta.MEDIA,
    val prazoTimestamp: Long? = null,
    val prazoOpcao: String = "Sem prazo",
    val pontosText: String = "20",
    val pontosSelecionados: Int = 20,
    val subtarefas: List<String> = emptyList(),
    val novaSubtarefaText: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

class CriarMetaViewModel(private val repository: AvancaJovemRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(CriarMetaUiState())
    val uiState: StateFlow<CriarMetaUiState> = _uiState.asStateFlow()

    fun onTituloChange(newTitulo: String) {
        _uiState.update { it.copy(titulo = newTitulo, errorMessage = null) }
    }

    fun onDescricaoChange(newDescricao: String) {
        _uiState.update { it.copy(descricao = newDescricao) }
    }

    fun onRecompensaChange(newRecompensa: String) {
        _uiState.update { it.copy(recompensa = newRecompensa) }
    }

    fun onCategoriaChange(newCategoria: String) {
        _uiState.update { it.copy(categoria = newCategoria) }
    }

    fun onPrioridadeChange(newPrioridade: PrioridadeMeta) {
        _uiState.update { it.copy(prioridade = newPrioridade) }
    }

    fun selectPrazoPreset(opcao: String) {
        val calendar = Calendar.getInstance()
        val timestamp: Long? = when (opcao) {
            "Hoje" -> {
                calendar.set(Calendar.HOUR_OF_DAY, 23)
                calendar.set(Calendar.MINUTE, 59)
                calendar.set(Calendar.SECOND, 59)
                calendar.timeInMillis
            }
            "Amanhã" -> {
                calendar.add(Calendar.DAY_OF_YEAR, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 23)
                calendar.set(Calendar.MINUTE, 59)
                calendar.set(Calendar.SECOND, 59)
                calendar.timeInMillis
            }
            "Em 3 dias" -> {
                calendar.add(Calendar.DAY_OF_YEAR, 3)
                calendar.set(Calendar.HOUR_OF_DAY, 23)
                calendar.set(Calendar.MINUTE, 59)
                calendar.set(Calendar.SECOND, 59)
                calendar.timeInMillis
            }
            "Em 1 semana" -> {
                calendar.add(Calendar.DAY_OF_YEAR, 7)
                calendar.set(Calendar.HOUR_OF_DAY, 23)
                calendar.set(Calendar.MINUTE, 59)
                calendar.set(Calendar.SECOND, 59)
                calendar.timeInMillis
            }
            else -> null
        }
        _uiState.update { it.copy(prazoOpcao = opcao, prazoTimestamp = timestamp) }
    }

    fun setPrazoTimestamp(timestamp: Long?) {
        _uiState.update { it.copy(prazoTimestamp = timestamp, prazoOpcao = if (timestamp != null) "Personalizado" else "Sem prazo") }
    }

    fun onPontosChange(newPontosText: String) {
        val parsed = newPontosText.filter { it.isDigit() }.toIntOrNull() ?: 0
        _uiState.update {
            it.copy(
                pontosText = newPontosText,
                pontosSelecionados = parsed,
                errorMessage = null
            )
        }
    }

    fun selectPontosChip(pontos: Int) {
        _uiState.update {
            it.copy(
                pontosText = pontos.toString(),
                pontosSelecionados = pontos,
                errorMessage = null
            )
        }
    }

    fun onNovaSubtarefaTextChange(text: String) {
        _uiState.update { it.copy(novaSubtarefaText = text) }
    }

    fun adicionarSubtarefa() {
        val text = _uiState.value.novaSubtarefaText.trim()
        if (text.isNotEmpty()) {
            _uiState.update {
                it.copy(
                    subtarefas = it.subtarefas + text,
                    novaSubtarefaText = ""
                )
            }
        }
    }

    fun removerSubtarefa(index: Int) {
        _uiState.update {
            val updated = it.subtarefas.toMutableList()
            if (index in updated.indices) {
                updated.removeAt(index)
            }
            it.copy(subtarefas = updated)
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun criarMeta() {
        val state = _uiState.value
        val tituloTrimmed = state.titulo.trim()

        if (tituloTrimmed.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Digite um título para sua meta.") }
            return
        }

        val pontos = state.pontosSelecionados
        if (pontos <= 0) {
            _uiState.update { it.copy(errorMessage = "Informe uma quantidade válida de pontos.") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val result = repository.criarMeta(
                titulo = tituloTrimmed,
                descricao = state.descricao.trim(),
                pontos = pontos,
                recompensa = state.recompensa.trim(),
                prioridade = state.prioridade,
                categoria = state.categoria,
                prazo = state.prazoTimestamp,
                subtarefasTitulos = state.subtarefas
            )

            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.localizedMessage ?: "Não foi possível salvar sua meta. Tente novamente."
                        )
                    }
                }
            )
        }
    }

    class Factory(private val repository: AvancaJovemRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CriarMetaViewModel(repository) as T
        }
    }
}
