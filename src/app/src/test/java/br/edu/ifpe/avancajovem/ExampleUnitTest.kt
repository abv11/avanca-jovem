package br.edu.ifpe.avancajovem

import br.edu.ifpe.avancajovem.model.Estudante
import br.edu.ifpe.avancajovem.model.Meta
import org.junit.Test
import org.junit.Assert.*

class ExampleUnitTest {
    @Test
    fun meta_creation_isCorrect() {
        val meta = Meta(id = 1L, titulo = "Estudar Matemática", descricao = "Equações", pontos = 20, concluida = false)
        assertEquals("Estudar Matemática", meta.titulo)
        assertEquals(20, meta.pontos)
        assertFalse(meta.concluida)
    }

    @Test
    fun estudante_pontos_update_isCorrect() {
        val estudante = Estudante(id = 1L, nome = "Estudante", pontos = 50)
        val novosPontos = estudante.pontos + 20
        val estudanteAtualizado = estudante.copy(pontos = novosPontos)
        assertEquals(70, estudanteAtualizado.pontos)
    }

    @Test
    fun ponto_conclusao_e_desconclusao_isCorrect() {
        var pontos = 0
        val metaPontos = 30

        // Concluir meta
        pontos += metaPontos
        assertEquals(30, pontos)

        // Desconcluir meta
        pontos = maxOf(0, pontos - metaPontos)
        assertEquals(0, pontos)

        // Concluir novamente
        pontos += metaPontos
        assertEquals(30, pontos)
    }

    @Test
    fun metas_separacao_em_andamento_e_concluidas() {
        val metas = listOf(
            Meta(id = 1L, titulo = "Meta 1", descricao = "", pontos = 10, concluida = false),
            Meta(id = 2L, titulo = "Meta 2", descricao = "", pontos = 20, concluida = true),
            Meta(id = 3L, titulo = "Meta 3", descricao = "", pontos = 15, concluida = false)
        )

        val emAndamento = metas.filter { !it.concluida }
        val concluidas = metas.filter { it.concluida }

        assertEquals(2, emAndamento.size)
        assertEquals(1, concluidas.size)
        assertEquals("Meta 1", emAndamento[0].titulo)
        assertEquals("Meta 3", emAndamento[1].titulo)
        assertEquals("Meta 2", concluidas[0].titulo)
    }
}
