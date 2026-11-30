package br.edu.ifpe.avancajovem.data.repository

import androidx.room.withTransaction
import br.edu.ifpe.avancajovem.data.local.AppDatabase
import br.edu.ifpe.avancajovem.data.local.entity.ConclusaoEntity
import br.edu.ifpe.avancajovem.data.local.entity.EstudanteEntity
import br.edu.ifpe.avancajovem.data.local.entity.MetaEntity
import br.edu.ifpe.avancajovem.data.local.entity.SubtarefaEntity
import br.edu.ifpe.avancajovem.model.Conclusao
import br.edu.ifpe.avancajovem.model.Estudante
import br.edu.ifpe.avancajovem.model.HistoricoItem
import br.edu.ifpe.avancajovem.model.Meta
import br.edu.ifpe.avancajovem.model.PrioridadeMeta
import br.edu.ifpe.avancajovem.model.Recompensa
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AvancaJovemRepository(private val database: AppDatabase) {

    private val estudanteDao = database.estudanteDao()
    private val metaDao = database.metaDao()
    private val recompensaDao = database.recompensaDao()
    private val conclusaoDao = database.conclusaoDao()
    private val subtarefaDao = database.subtarefaDao()

    val estudanteFlow: Flow<Estudante> = estudanteDao.getEstudanteFlow(1L).map { entity ->
        entity?.toDomain() ?: Estudante(id = 1L, nome = "Estudante", pontos = 0)
    }

    val metasFlow: Flow<List<Meta>> = metaDao.getActiveMetasFlow().map { list ->
        list.map { it.toDomain() }
    }

    val metasArquivadasFlow: Flow<List<Meta>> = metaDao.getArquivadasMetasFlow().map { list ->
        list.map { it.toDomain() }
    }

    val metasLixeiraFlow: Flow<List<Meta>> = metaDao.getLixeiraMetasFlow().map { list ->
        list.map { it.toDomain() }
    }

    fun getMetaByIdFlow(id: Long): Flow<Meta?> = metaDao.getMetaByIdFlow(id).map { it?.toDomain() }

    val recompensasFlow: Flow<List<Recompensa>> = recompensaDao.getAllRecompensasFlow().map { list ->
        list.map { it.toDomain() }
    }

    val historicoFlow: Flow<List<HistoricoItem>> = conclusaoDao.getHistoricoFlow()

    suspend fun criarMeta(
        titulo: String,
        descricao: String,
        pontos: Int,
        recompensa: String = "",
        prioridade: PrioridadeMeta = PrioridadeMeta.MEDIA,
        categoria: String = "Geral",
        prazo: Long? = null,
        subtarefasTitulos: List<String> = emptyList()
    ): Result<Long> {
        return try {
            val titleTrimmed = titulo.trim()
            if (titleTrimmed.isEmpty()) {
                return Result.failure(IllegalArgumentException("Digite um título para sua meta."))
            }
            if (pontos <= 0) {
                return Result.failure(IllegalArgumentException("Informe uma quantidade válida de pontos."))
            }

            database.withTransaction {
                val metaEntity = MetaEntity(
                    titulo = titleTrimmed,
                    descricao = descricao.trim(),
                    pontos = pontos,
                    concluida = false,
                    recompensa = recompensa.trim(),
                    favorita = false,
                    prioridade = prioridade.name,
                    categoria = if (categoria.isNotBlank()) categoria.trim() else "Geral",
                    prazo = prazo,
                    dataCriacao = System.currentTimeMillis(),
                    arquivada = false,
                    excluida = false
                )
                val newId = metaDao.insertMeta(metaEntity)

                val validSubtarefas = subtarefasTitulos.map { it.trim() }.filter { it.isNotEmpty() }
                if (validSubtarefas.isNotEmpty()) {
                    val subEntities = validSubtarefas.map { title ->
                        SubtarefaEntity(
                            metaId = newId,
                            titulo = title,
                            concluida = false
                        )
                    }
                    subtarefaDao.insertSubtarefas(subEntities)
                }

                Result.success(newId)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun atualizarMeta(
        id: Long,
        titulo: String,
        descricao: String,
        pontos: Int,
        recompensa: String = "",
        prioridade: PrioridadeMeta = PrioridadeMeta.MEDIA,
        categoria: String = "Geral",
        prazo: Long? = null
    ): Result<Boolean> {
        return try {
            val titleTrimmed = titulo.trim()
            if (titleTrimmed.isEmpty()) {
                return Result.failure(IllegalArgumentException("Digite um título para sua meta."))
            }
            if (pontos <= 0) {
                return Result.failure(IllegalArgumentException("Informe uma quantidade válida de pontos."))
            }

            database.withTransaction {
                val metaWithSub = metaDao.getMetaById(id)
                    ?: return@withTransaction Result.failure(NoSuchElementException("Meta não encontrada."))

                val oldEntity = metaWithSub.meta
                val deltaPontos = pontos - oldEntity.pontos

                if (oldEntity.concluida && deltaPontos != 0) {
                    val conclusao = conclusaoDao.getConclusaoByMetaId(id)
                    if (conclusao != null) {
                        val novaConclusao = conclusao.copy(pontosRecebidos = pontos)
                        conclusaoDao.insertConclusao(novaConclusao)
                    }

                    val estudante = estudanteDao.getEstudanteSync(1L)
                    if (estudante != null) {
                        val novoSaldo = maxOf(0, estudante.pontos + deltaPontos)
                        estudanteDao.insertOrUpdate(estudante.copy(pontos = novoSaldo))
                    }
                }

                val updatedEntity = oldEntity.copy(
                    titulo = titleTrimmed,
                    descricao = descricao.trim(),
                    pontos = pontos,
                    recompensa = recompensa.trim(),
                    prioridade = prioridade.name,
                    categoria = if (categoria.isNotBlank()) categoria.trim() else "Geral",
                    prazo = prazo
                )
                metaDao.updateMeta(updatedEntity)
                Result.success(true)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun alternarConclusaoMeta(metaId: Long): Result<Boolean> {
        return try {
            database.withTransaction {
                val metaWithSub = metaDao.getMetaById(metaId)
                    ?: return@withTransaction Result.failure(NoSuchElementException("Meta não encontrada."))

                val metaEntity = metaWithSub.meta
                val novoEstado = !metaEntity.concluida
                val now = System.currentTimeMillis()

                val metaAtualizada = metaEntity.copy(
                    concluida = novoEstado,
                    dataConclusao = if (novoEstado) now else null
                )
                metaDao.updateMeta(metaAtualizada)

                // If meta has subtarefas and set to completed, set all subtarefas to completed as well
                if (novoEstado && metaWithSub.subtarefas.isNotEmpty()) {
                    val updatedSubs = metaWithSub.subtarefas.map { it.copy(concluida = true) }
                    subtarefaDao.insertSubtarefas(updatedSubs)
                }

                var estudante = estudanteDao.getEstudanteSync(1L)
                if (estudante == null) {
                    estudante = EstudanteEntity(id = 1L, nome = "Estudante", pontos = 0)
                    estudanteDao.insertOrUpdate(estudante)
                }

                if (novoEstado) {
                    val conclusaoExistente = conclusaoDao.getConclusaoByMetaId(metaId)
                    if (conclusaoExistente == null) {
                        val conclusao = ConclusaoEntity(
                            metaId = metaId,
                            dataConclusao = now,
                            pontosRecebidos = metaEntity.pontos
                        )
                        conclusaoDao.insertConclusao(conclusao)
                        estudanteDao.addPontos(1L, metaEntity.pontos)
                    }
                } else {
                    val conclusaoExistente = conclusaoDao.getConclusaoByMetaId(metaId)
                    val pontosRemover = conclusaoExistente?.pontosRecebidos ?: metaEntity.pontos
                    if (conclusaoExistente != null) {
                        conclusaoDao.deleteConclusaoByMetaId(metaId)
                    }
                    val estudanteAtual = estudanteDao.getEstudanteSync(1L)
                    val saldoAtual = estudanteAtual?.pontos ?: 0
                    val novoSaldo = maxOf(0, saldoAtual - pontosRemover)
                    estudanteDao.insertOrUpdate(
                        (estudanteAtual ?: EstudanteEntity(id = 1L, nome = "Estudante", pontos = 0)).copy(pontos = novoSaldo)
                    )
                }

                Result.success(novoEstado)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun concluirMeta(metaId: Long): Result<Boolean> {
        return try {
            database.withTransaction {
                val metaWithSub = metaDao.getMetaById(metaId)
                    ?: return@withTransaction Result.failure(NoSuchElementException("Meta não encontrada."))

                val metaEntity = metaWithSub.meta
                if (metaEntity.concluida) {
                    return@withTransaction Result.success(false)
                }

                val now = System.currentTimeMillis()
                val metaConcluida = metaEntity.copy(
                    concluida = true,
                    dataConclusao = now
                )
                metaDao.updateMeta(metaConcluida)

                if (metaWithSub.subtarefas.isNotEmpty()) {
                    val updatedSubs = metaWithSub.subtarefas.map { it.copy(concluida = true) }
                    subtarefaDao.insertSubtarefas(updatedSubs)
                }

                val conclusaoExistente = conclusaoDao.getConclusaoByMetaId(metaId)
                if (conclusaoExistente == null) {
                    val conclusao = ConclusaoEntity(
                        metaId = metaId,
                        dataConclusao = now,
                        pontosRecebidos = metaEntity.pontos
                    )
                    conclusaoDao.insertConclusao(conclusao)

                    var estudante = estudanteDao.getEstudanteSync(1L)
                    if (estudante == null) {
                        estudante = EstudanteEntity(id = 1L, nome = "Estudante", pontos = 0)
                        estudanteDao.insertOrUpdate(estudante)
                    }
                    estudanteDao.addPontos(1L, metaEntity.pontos)
                }

                Result.success(true)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Envia a meta para a lixeira (Soft Delete).
     * Se a meta estava concluída, remove temporariamente os pontos do estudante
     * e a conclusão para manter o saldo consistente.
     */
    suspend fun softDeleteMeta(metaId: Long): Result<Boolean> {
        return try {
            database.withTransaction {
                val metaEntity = metaDao.getMetaEntityById(metaId)
                    ?: return@withTransaction Result.failure(NoSuchElementException("Meta não encontrada."))

                if (metaEntity.concluida) {
                    val conclusao = conclusaoDao.getConclusaoByMetaId(metaId)
                    val pontosRemover = conclusao?.pontosRecebidos ?: metaEntity.pontos
                    if (conclusao != null) {
                        conclusaoDao.deleteConclusaoByMetaId(metaId)
                    }
                    val estudante = estudanteDao.getEstudanteSync(1L)
                    if (estudante != null) {
                        val novoSaldo = maxOf(0, estudante.pontos - pontosRemover)
                        estudanteDao.insertOrUpdate(estudante.copy(pontos = novoSaldo))
                    }
                }

                val updated = metaEntity.copy(
                    excluida = true,
                    dataExclusao = System.currentTimeMillis()
                )
                metaDao.updateMeta(updated)
                Result.success(true)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Restaura uma meta da lixeira.
     * Se a meta estava concluída antes da exclusão, recria o registro de conclusão
     * e devolve os pontos ao estudante sem duplicá-los.
     */
    suspend fun restaurarMeta(metaId: Long): Result<Boolean> {
        return try {
            database.withTransaction {
                val metaEntity = metaDao.getMetaEntityById(metaId)
                    ?: return@withTransaction Result.failure(NoSuchElementException("Meta não encontrada."))

                if (!metaEntity.excluida) {
                    return@withTransaction Result.success(true)
                }

                if (metaEntity.concluida) {
                    val conclusaoExistente = conclusaoDao.getConclusaoByMetaId(metaId)
                    if (conclusaoExistente == null) {
                        val conclusao = ConclusaoEntity(
                            metaId = metaId,
                            dataConclusao = metaEntity.dataConclusao ?: System.currentTimeMillis(),
                            pontosRecebidos = metaEntity.pontos
                        )
                        conclusaoDao.insertConclusao(conclusao)

                        var estudante = estudanteDao.getEstudanteSync(1L)
                        if (estudante == null) {
                            estudante = EstudanteEntity(id = 1L, nome = "Estudante", pontos = 0)
                            estudanteDao.insertOrUpdate(estudante)
                        }
                        estudanteDao.addPontos(1L, metaEntity.pontos)
                    }
                }

                val restored = metaEntity.copy(
                    excluida = false,
                    dataExclusao = null
                )
                metaDao.updateMeta(restored)
                Result.success(true)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Exclusão permanente de uma meta individual.
     */
    suspend fun deleteMetaPermanente(metaId: Long): Result<Boolean> {
        return try {
            database.withTransaction {
                val metaEntity = metaDao.getMetaEntityById(metaId)
                    ?: return@withTransaction Result.failure(NoSuchElementException("Meta não encontrada."))

                // Ensure conclusao is deleted
                conclusaoDao.deleteConclusaoByMetaId(metaId)
                metaDao.deleteMeta(metaEntity)
                Result.success(true)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Esvazia toda a lixeira (exclusão permanente de todas as metas na lixeira).
     */
    suspend fun emptyTrash(): Result<Boolean> {
        return try {
            database.withTransaction {
                metaDao.emptyTrash()
                Result.success(true)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Mantida para retrocompatibilidade com telas antigas: delega para softDeleteMeta.
     */
    suspend fun deleteMeta(metaId: Long): Result<Boolean> {
        return softDeleteMeta(metaId)
    }

    /**
     * Duplica uma meta existente, criando um registro totalmente independente com título (Cópia).
     */
    suspend fun duplicarMeta(metaId: Long): Result<Long> {
        return try {
            database.withTransaction {
                val origWithSub = metaDao.getMetaById(metaId)
                    ?: return@withTransaction Result.failure(NoSuchElementException("Meta não encontrada."))

                val orig = origWithSub.meta
                val copyEntity = MetaEntity(
                    titulo = "${orig.titulo} (Cópia)",
                    descricao = orig.descricao,
                    pontos = orig.pontos,
                    concluida = false,
                    recompensa = orig.recompensa,
                    favorita = false,
                    prioridade = orig.prioridade,
                    categoria = orig.categoria,
                    prazo = orig.prazo,
                    dataCriacao = System.currentTimeMillis(),
                    dataConclusao = null,
                    arquivada = false,
                    excluida = false,
                    dataExclusao = null
                )
                val newId = metaDao.insertMeta(copyEntity)

                if (origWithSub.subtarefas.isNotEmpty()) {
                    val subCopies = origWithSub.subtarefas.map { sub ->
                        SubtarefaEntity(
                            metaId = newId,
                            titulo = sub.titulo,
                            concluida = false
                        )
                    }
                    subtarefaDao.insertSubtarefas(subCopies)
                }

                Result.success(newId)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun arquivarMeta(metaId: Long, arquivar: Boolean): Result<Boolean> {
        return try {
            database.withTransaction {
                val meta = metaDao.getMetaEntityById(metaId)
                    ?: return@withTransaction Result.failure(NoSuchElementException("Meta não encontrada."))

                metaDao.updateMeta(meta.copy(arquivada = arquivar))
                Result.success(true)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleFavorita(metaId: Long): Result<Boolean> {
        return try {
            database.withTransaction {
                val meta = metaDao.getMetaEntityById(metaId)
                    ?: return@withTransaction Result.failure(NoSuchElementException("Meta não encontrada."))

                val novoEstado = !meta.favorita
                metaDao.updateMeta(meta.copy(favorita = novoEstado))
                Result.success(novoEstado)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun adicionarSubtarefa(metaId: Long, titulo: String): Result<Long> {
        return try {
            val titleTrimmed = titulo.trim()
            if (titleTrimmed.isEmpty()) {
                return Result.failure(IllegalArgumentException("Digite um título para a subtarefa."))
            }

            val entity = SubtarefaEntity(
                metaId = metaId,
                titulo = titleTrimmed,
                concluida = false
            )
            val subId = subtarefaDao.insertSubtarefa(entity)
            Result.success(subId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun alternarSubtarefa(subtarefaId: Long, metaId: Long): Result<Boolean> {
        return try {
            database.withTransaction {
                val subs = subtarefaDao.getSubtarefasForMeta(metaId)
                val targetSub = subs.find { it.id == subtarefaId }
                    ?: return@withTransaction Result.failure(NoSuchElementException("Subtarefa não encontrada."))

                val novoEstadoSub = !targetSub.concluida
                subtarefaDao.updateSubtarefa(targetSub.copy(concluida = novoEstadoSub))

                val updatedSubs = subtarefaDao.getSubtarefasForMeta(metaId)
                val metaWithSub = metaDao.getMetaById(metaId)

                if (metaWithSub != null) {
                    val allCompleted = updatedSubs.isNotEmpty() && updatedSubs.all { it.concluida }
                    val meta = metaWithSub.meta

                    if (allCompleted && !meta.concluida) {
                        concluirMeta(metaId)
                    } else if (!allCompleted && meta.concluida && !novoEstadoSub) {
                        // If user unchecks a subtask while goal was marked completed, update goal completion status
                        val conclusaoExistente = conclusaoDao.getConclusaoByMetaId(metaId)
                        val pontosRemover = conclusaoExistente?.pontosRecebidos ?: meta.pontos
                        if (conclusaoExistente != null) {
                            conclusaoDao.deleteConclusaoByMetaId(metaId)
                        }
                        val estudanteAtual = estudanteDao.getEstudanteSync(1L)
                        if (estudanteAtual != null) {
                            val novoSaldo = maxOf(0, estudanteAtual.pontos - pontosRemover)
                            estudanteDao.insertOrUpdate(estudanteAtual.copy(pontos = novoSaldo))
                        }
                        metaDao.updateMeta(meta.copy(concluida = false, dataConclusao = null))
                    }
                }

                Result.success(novoEstadoSub)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteSubtarefa(subtarefaId: Long, metaId: Long): Result<Boolean> {
        return try {
            database.withTransaction {
                subtarefaDao.deleteSubtarefaById(subtarefaId)
                Result.success(true)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
