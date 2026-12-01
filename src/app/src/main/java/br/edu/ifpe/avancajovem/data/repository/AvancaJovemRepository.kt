package br.edu.ifpe.avancajovem.data.repository

import androidx.room.withTransaction
import br.edu.ifpe.avancajovem.data.local.AppDatabase
import br.edu.ifpe.avancajovem.data.local.entity.ConclusaoEntity
import br.edu.ifpe.avancajovem.data.local.entity.EstudanteEntity
import br.edu.ifpe.avancajovem.data.local.entity.MetaEntity
import br.edu.ifpe.avancajovem.data.local.entity.RecompensaEntity
import br.edu.ifpe.avancajovem.model.Conclusao
import br.edu.ifpe.avancajovem.model.Estudante
import br.edu.ifpe.avancajovem.model.HistoricoItem
import br.edu.ifpe.avancajovem.model.Meta
import br.edu.ifpe.avancajovem.model.Recompensa
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AvancaJovemRepository(private val database: AppDatabase) {

    private val estudanteDao = database.estudanteDao()
    private val metaDao = database.metaDao()
    private val recompensaDao = database.recompensaDao()
    private val conclusaoDao = database.conclusaoDao()

    val estudanteFlow: Flow<Estudante> = estudanteDao.getEstudanteFlow(1L).map { entity ->
        entity?.toDomain() ?: Estudante(id = 1L, nome = "Estudante", pontos = 0)
    }

    val metasFlow: Flow<List<Meta>> = metaDao.getAllMetasFlow().map { list ->
        list.map { it.toDomain() }
    }

    fun getMetaByIdFlow(id: Long): Flow<Meta?> = metaDao.getMetaByIdFlow(id).map { it?.toDomain() }

    val recompensasFlow: Flow<List<Recompensa>> = recompensaDao.getAllRecompensasFlow().map { list ->
        list.map { it.toDomain() }
    }

    val historicoFlow: Flow<List<HistoricoItem>> = conclusaoDao.getHistoricoFlow()

    suspend fun criarMeta(titulo: String, descricao: String, pontos: Int, recompensa: String = ""): Result<Long> {
        return try {
            val titleTrimmed = titulo.trim()
            if (titleTrimmed.isEmpty()) {
                return Result.failure(IllegalArgumentException("Digite um título para sua meta."))
            }
            if (pontos <= 0) {
                return Result.failure(IllegalArgumentException("Informe uma quantidade válida de pontos."))
            }

            val metaEntity = MetaEntity(
                titulo = titleTrimmed,
                descricao = descricao.trim(),
                pontos = pontos,
                concluida = false,
                recompensa = recompensa.trim()
            )
            val newId = metaDao.insertMeta(metaEntity)
            Result.success(newId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Alterna o estado de conclusão de uma meta (Toggle).
     * Se estiver concluída, passa a ser pendente e remove os pontos recebidos.
     * Se estiver pendente, passa a ser concluída e adiciona os pontos.
     */
    suspend fun alternarConclusaoMeta(metaId: Long): Result<Boolean> {
        return try {
            database.withTransaction {
                val metaEntity = metaDao.getMetaById(metaId)
                    ?: return@withTransaction Result.failure(NoSuchElementException("Meta não encontrada."))

                val novoEstado = !metaEntity.concluida
                val metaAtualizada = metaEntity.copy(concluida = novoEstado)
                metaDao.updateMeta(metaAtualizada)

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
                            dataConclusao = System.currentTimeMillis(),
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

    /**
     * REGRA CRÍTICA DE NEGÓCIO:
     * Uma meta só pode gerar pontos UMA VEZ por conclusão.
     */
    suspend fun concluirMeta(metaId: Long): Result<Boolean> {
        return try {
            database.withTransaction {
                val metaEntity = metaDao.getMetaById(metaId)
                    ?: return@withTransaction Result.failure(NoSuchElementException("Meta não encontrada."))

                // Se já estiver concluída, NUNCA adicionar pontos novamente
                if (metaEntity.concluida) {
                    return@withTransaction Result.success(false)
                }

                // Mark meta as completed
                val metaConcluida = metaEntity.copy(concluida = true)
                metaDao.updateMeta(metaConcluida)

                val conclusaoExistente = conclusaoDao.getConclusaoByMetaId(metaId)
                if (conclusaoExistente == null) {
                    val conclusao = ConclusaoEntity(
                        metaId = metaId,
                        dataConclusao = System.currentTimeMillis(),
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

    suspend fun deleteMeta(metaId: Long): Result<Boolean> {
        return try {
            database.withTransaction {
                val meta = metaDao.getMetaById(metaId)
                    ?: return@withTransaction Result.failure(NoSuchElementException("Meta não encontrada."))

                if (meta.concluida) {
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
                }

                metaDao.deleteMeta(meta)
                Result.success(true)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun upsertRecompensa(nome: String, descricao: String, pontos: Int, id: Long = 0L): Result<Long> {
        return try {
            val nomeTrimmed = nome.trim()
            if (nomeTrimmed.isEmpty()) {
                return Result.failure(IllegalArgumentException("O nome da recompensa não pode ser vazio."))
            }
            if (pontos <= 0) {
                return Result.failure(IllegalArgumentException("Informe uma pontuação válida."))
            }

            val entity = RecompensaEntity(
                id = id,
                nome = nomeTrimmed,
                descricao = descricao.trim(),
                pontosNecessarios = pontos
            )
            val resultId = recompensaDao.insertRecompensa(entity)
            Result.success(resultId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteRecompensa(recompensa: Recompensa): Result<Boolean> {
        return try {
            recompensaDao.deleteRecompensa(RecompensaEntity.fromDomain(recompensa))
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun atualizarMeta(id: Long, titulo: String, descricao: String, pontos: Int, recompensa: String = ""): Result<Boolean> {
        return try {
            val titleTrimmed = titulo.trim()
            if (titleTrimmed.isEmpty()) {
                return Result.failure(IllegalArgumentException("Digite um título para sua meta."))
            }
            if (pontos <= 0) {
                return Result.failure(IllegalArgumentException("Informe uma quantidade válida de pontos."))
            }

            val metaExistente = metaDao.getMetaById(id)
                ?: return Result.failure(NoSuchElementException("Meta não encontrada."))

            val metaAtualizada = metaExistente.copy(
                titulo = titleTrimmed,
                descricao = descricao.trim(),
                pontos = pontos,
                recompensa = recompensa.trim()
            )
            metaDao.updateMeta(metaAtualizada)
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}