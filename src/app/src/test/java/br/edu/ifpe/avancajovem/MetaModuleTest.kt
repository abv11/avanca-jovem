package br.edu.ifpe.avancajovem

import br.edu.ifpe.avancajovem.model.Meta
import br.edu.ifpe.avancajovem.model.PrioridadeMeta
import br.edu.ifpe.avancajovem.model.Subtarefa
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MetaModuleTest {

    @Test
    fun meta_subtarefas_progressoPercentual_isCorrect() {
        val metaSemSubtarefas = Meta(
            id = 1L,
            titulo = "Meta sem subtarefas",
            pontos = 20,
            concluida = false
        )
        assertEquals(0, metaSemSubtarefas.progressoPercentual)

        val metaSemSubtarefasConcluida = metaSemSubtarefas.copy(concluida = true)
        assertEquals(100, metaSemSubtarefasConcluida.progressoPercentual)

        val subtarefas = listOf(
            Subtarefa(id = 1, metaId = 2, titulo = "Sub 1", concluida = true),
            Subtarefa(id = 2, metaId = 2, titulo = "Sub 2", concluida = true),
            Subtarefa(id = 3, metaId = 2, titulo = "Sub 3", concluida = false),
            Subtarefa(id = 4, metaId = 2, titulo = "Sub 4", concluida = false)
        )
        val metaComSubtarefas = Meta(
            id = 2L,
            titulo = "Meta com subtarefas",
            pontos = 40,
            subtarefas = subtarefas
        )
        // 2/4 = 50%
        assertEquals(50, metaComSubtarefas.progressoPercentual)
    }

    @Test
    fun meta_atrasada_identification_isCorrect() {
        val passado = System.currentTimeMillis() - 100_000L
        val futuro = System.currentTimeMillis() + 100_000L

        val metaAtrasada = Meta(
            id = 1L,
            titulo = "Meta Atrasada",
            pontos = 10,
            concluida = false,
            prazo = passado
        )
        assertTrue(metaAtrasada.atrasada)

        val metaNoPrazo = Meta(
            id = 2L,
            titulo = "Meta No Prazo",
            pontos = 10,
            concluida = false,
            prazo = futuro
        )
        assertFalse(metaNoPrazo.atrasada)

        val metaConcluidaVencida = metaAtrasada.copy(concluida = true)
        assertFalse(metaConcluidaVencida.atrasada)
    }

    @Test
    fun meta_prioridade_e_categoria_defaults() {
        val meta = Meta(
            id = 1L,
            titulo = "Nova Meta",
            pontos = 20
        )
        assertEquals(PrioridadeMeta.MEDIA, meta.prioridade)
        assertEquals("Geral", meta.categoria)
        assertFalse(meta.favorita)
        assertFalse(meta.arquivada)
        assertFalse(meta.excluida)
    }

    @Test
    fun meta_duplicacao_logic() {
        val original = Meta(
            id = 10L,
            titulo = "Estudar Kotlin",
            descricao = "Revisar Coroutines",
            pontos = 30,
            concluida = true,
            favorita = true,
            prioridade = PrioridadeMeta.ALTA,
            categoria = "Estudos",
            subtarefas = listOf(Subtarefa(id = 1, metaId = 10, titulo = "Sub 1", concluida = true))
        )

        // Simula duplicação
        val duplicada = original.copy(
            id = 0L,
            titulo = "${original.titulo} (Cópia)",
            concluida = false,
            favorita = false,
            arquivada = false,
            excluida = false,
            subtarefas = original.subtarefas.map { it.copy(id = 0L, metaId = 0L, concluida = false) }
        )

        assertEquals("Estudar Kotlin (Cópia)", duplicada.titulo)
        assertEquals(0L, duplicada.id)
        assertFalse(duplicada.concluida)
        assertFalse(duplicada.favorita)
        assertEquals(PrioridadeMeta.ALTA, duplicada.prioridade)
        assertEquals("Estudos", duplicada.categoria)
        assertEquals(1, duplicada.subtarefas.size)
        assertFalse(duplicada.subtarefas[0].concluida)
    }

    @Test
    fun ordenacao_metas_por_prioridade_e_pontos() {
        val m1 = Meta(id = 1L, titulo = "M1", pontos = 10, prioridade = PrioridadeMeta.BAIXA)
        val m2 = Meta(id = 2L, titulo = "M2", pontos = 50, prioridade = PrioridadeMeta.ALTA)
        val m3 = Meta(id = 3L, titulo = "M3", pontos = 30, prioridade = PrioridadeMeta.MEDIA)

        val lista = listOf(m1, m2, m3)

        val ordenadaPrioridadeDesc = lista.sortedByDescending { it.prioridade.ordinal }
        assertEquals(PrioridadeMeta.ALTA, ordenadaPrioridadeDesc[0].prioridade)
        assertEquals(PrioridadeMeta.MEDIA, ordenadaPrioridadeDesc[1].prioridade)
        assertEquals(PrioridadeMeta.BAIXA, ordenadaPrioridadeDesc[2].prioridade)

        val ordenadaPontosDesc = lista.sortedByDescending { it.pontos }
        assertEquals(50, ordenadaPontosDesc[0].pontos)
        assertEquals(30, ordenadaPontosDesc[1].pontos)
        assertEquals(10, ordenadaPontosDesc[2].pontos)
    }
}
