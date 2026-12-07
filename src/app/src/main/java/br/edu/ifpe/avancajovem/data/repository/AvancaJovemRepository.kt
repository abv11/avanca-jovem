package br.edu.ifpe.avancajovem.data.repository

import androidx.room.withTransaction
import br.edu.ifpe.avancajovem.data.local.AppDatabase
import br.edu.ifpe.avancajovem.data.local.LEGACY_OWNER_UID
import br.edu.ifpe.avancajovem.data.local.entity.ConclusaoEntity
import br.edu.ifpe.avancajovem.data.local.entity.EstudanteEntity
import br.edu.ifpe.avancajovem.data.local.entity.LegacyMigrationEntity
import br.edu.ifpe.avancajovem.data.local.entity.MetaEntity
import br.edu.ifpe.avancajovem.data.local.entity.RecompensaEntity
import br.edu.ifpe.avancajovem.data.local.entity.SubtarefaEntity
import br.edu.ifpe.avancajovem.model.Conclusao
import br.edu.ifpe.avancajovem.model.Estudante
import br.edu.ifpe.avancajovem.model.HistoricoItem
import br.edu.ifpe.avancajovem.model.Meta
import br.edu.ifpe.avancajovem.model.PrioridadeMeta
import br.edu.ifpe.avancajovem.model.Recompensa
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import java.util.UUID

data class LegacyImportSummary(
    val metasImportadas: Int,
    val conclusoesImportadas: Int,
    val pontosImportados: Int
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class AvancaJovemRepository(private val database: AppDatabase) {

    private val estudanteDao = database.estudanteDao()
    private val metaDao = database.metaDao()
    private val recompensaDao = database.recompensaDao()
    private val conclusaoDao = database.conclusaoDao()
    private val legacyMigrationDao = database.legacyMigrationDao()
    private val subtarefaDao = database.subtarefaDao()

    private val activeOwnerUid = MutableStateFlow(LEGACY_OWNER_UID)

    fun getActiveOwnerUid(): String = activeOwnerUid.value

    fun setActiveOwnerUid(ownerUid: String) {
        val normalizedUid = ownerUid.trim()
        activeOwnerUid.value = normalizedUid.ifEmpty { LEGACY_OWNER_UID }
    }

    val estudanteFlow: Flow<Estudante> = activeOwnerUid.flatMapLatest { ownerUid ->
        estudanteDao.getEstudanteFlow(1L, ownerUid)
    }.map { entity ->
        entity?.toDomain() ?: Estudante(id = 1L, nome = "Estudante", pontos = 0)
    }

    val metasFlow: Flow<List<Meta>> = activeOwnerUid.flatMapLatest { ownerUid ->
        metaDao.getAllMetasFlow(ownerUid)
    }.map { list -> list.map { it.toDomain() } }

    val metasArquivadasFlow: Flow<List<Meta>> = activeOwnerUid.flatMapLatest { ownerUid ->
        metaDao.getMetasArquivadasFlow(ownerUid)
    }.map { list -> list.map { it.toDomain() } }

    val metasLixeiraFlow: Flow<List<Meta>> = activeOwnerUid.flatMapLatest { ownerUid ->
        metaDao.getMetasLixeiraFlow(ownerUid)
    }.map { list -> list.map { it.toDomain() } }

    fun getMetaByIdFlow(id: Long): Flow<Meta?> =
        activeOwnerUid.flatMapLatest { ownerUid ->
            metaDao.getMetaByIdFlow(id, ownerUid)
        }.map { it?.toDomain() }

    val recompensasFlow: Flow<List<Recompensa>> =
        recompensaDao.getAllRecompensasFlow().map { list ->
            list.map { it.toDomain() }
        }

    val historicoFlow: Flow<List<HistoricoItem>> =
        activeOwnerUid.flatMapLatest { ownerUid ->
            conclusaoDao.getHistoricoFlow(ownerUid)
        }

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

            val now = System.currentTimeMillis()
            val ownerUid = activeOwnerUid.value
            val metaEntity = MetaEntity(
                titulo = titleTrimmed,
                descricao = descricao.trim(),
                pontos = pontos,
                concluida = false,
                recompensa = recompensa.trim(),
                favorita = false,
                prioridade = prioridade.name,
                categoria = categoria.ifBlank { "Geral" }.trim(),
                prazo = prazo,
                dataCriacao = now,
                arquivada = false,
                excluida = false,
                ownerUid = ownerUid,
                remoteId = "meta-${UUID.randomUUID()}",
                updatedAt = now,
                revision = 1,
                deleted = false
            )
            val metaId = metaDao.insertMeta(metaEntity)
            if (subtarefasTitulos.isNotEmpty()) {
                val subtarefas = subtarefasTitulos
                    .filter { it.isNotBlank() }
                    .map { SubtarefaEntity(metaId = metaId, titulo = it.trim(), concluida = false) }
                if (subtarefas.isNotEmpty()) {
                    subtarefaDao.insertSubtarefas(subtarefas)
                }
            }
            Result.success(metaId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun alternarConclusaoMeta(metaId: Long): Result<Boolean> {
        return try {
            val ownerUid = activeOwnerUid.value
            val now = System.currentTimeMillis()
            database.withTransaction {
                val metaEntity = metaDao.getMetaById(metaId, ownerUid)
                    ?: return@withTransaction Result.failure(
                        NoSuchElementException("Meta não encontrada.")
                    )

                val novoEstado = !metaEntity.concluida
                val metaAtualizada = metaEntity.copy(
                    concluida = novoEstado,
                    dataConclusao = if (novoEstado) now else null,
                    updatedAt = now,
                    revision = metaEntity.revision + 1
                )
                metaDao.updateMeta(metaAtualizada)

                var estudante = estudanteDao.getEstudanteSync(1L, ownerUid)
                if (estudante == null) {
                    estudante = EstudanteEntity(
                        id = 1L,
                        nome = "Estudante",
                        pontos = 0,
                        ownerUid = ownerUid,
                        updatedAt = now,
                        revision = 1
                    )
                    estudanteDao.insertOrUpdate(estudante)
                }

                if (novoEstado) {
                    val conclusaoExistente =
                        conclusaoDao.getConclusaoByMetaId(metaId, ownerUid)
                    if (conclusaoExistente == null || conclusaoExistente.deleted) {
                        val conclusao = ConclusaoEntity(
                            metaId = metaId,
                            dataConclusao = now,
                            pontosRecebidos = metaEntity.pontos,
                            ownerUid = ownerUid,
                            remoteId = "conclusao-${UUID.randomUUID()}",
                            updatedAt = now,
                            revision = 1,
                            deleted = false
                        )
                        conclusaoDao.insertConclusao(conclusao)
                        estudanteDao.addPontos(1L, ownerUid, metaEntity.pontos, now)
                    }
                } else {
                    val conclusaoExistente =
                        conclusaoDao.getConclusaoByMetaId(metaId, ownerUid)
                    val pontosRemover =
                        conclusaoExistente?.pontosRecebidos ?: metaEntity.pontos
                    if (conclusaoExistente != null) {
                        conclusaoDao.deleteConclusaoByMetaId(metaId, ownerUid, now)
                    }
                    val estudanteAtual =
                        estudanteDao.getEstudanteSync(1L, ownerUid)
                    val novoSaldo =
                        maxOf(0, (estudanteAtual?.pontos ?: 0) - pontosRemover)
                    estudanteDao.insertOrUpdate(
                        (estudanteAtual
                            ?: EstudanteEntity(
                                id = 1L,
                                nome = "Estudante",
                                pontos = 0,
                                ownerUid = ownerUid
                            )
                            ).copy(
                            pontos = novoSaldo,
                            updatedAt = now,
                            revision = (estudanteAtual?.revision ?: 0) + 1
                        )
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
            val ownerUid = activeOwnerUid.value
            val now = System.currentTimeMillis()
            database.withTransaction {
                val metaEntity = metaDao.getMetaById(metaId, ownerUid)
                    ?: return@withTransaction Result.failure(
                        NoSuchElementException("Meta não encontrada.")
                    )
                if (metaEntity.concluida) {
                    return@withTransaction Result.success(false)
                }

                val conclusaoExistente =
                    conclusaoDao.getConclusaoByMetaId(metaId, ownerUid)
                if (conclusaoExistente == null || conclusaoExistente.deleted) {
                    metaDao.updateMeta(
                        metaEntity.copy(
                            concluida = true,
                            dataConclusao = now,
                            updatedAt = now,
                            revision = metaEntity.revision + 1
                        )
                    )
                    conclusaoDao.insertConclusao(
                        ConclusaoEntity(
                            metaId = metaId,
                            dataConclusao = now,
                            pontosRecebidos = metaEntity.pontos,
                            ownerUid = ownerUid,
                            remoteId = "conclusao-${UUID.randomUUID()}",
                            updatedAt = now,
                            revision = 1,
                            deleted = false
                        )
                    )
                    val estudante =
                        estudanteDao.getEstudanteSync(1L, ownerUid)
                            ?: EstudanteEntity(
                                id = 1L,
                                nome = "Estudante",
                                pontos = 0,
                                ownerUid = ownerUid
                            )
                    estudanteDao.insertOrUpdate(estudante)
                    estudanteDao.addPontos(1L, ownerUid, metaEntity.pontos, now)
                    Result.success(true)
                } else {
                    Result.success(false)
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleFavorita(metaId: Long): Result<Boolean> {
        return try {
            val ownerUid = activeOwnerUid.value
            val now = System.currentTimeMillis()
            val meta = metaDao.getMetaById(metaId, ownerUid)
                ?: return Result.failure(NoSuchElementException("Meta não encontrada."))
            val novoFavorita = !meta.favorita
            metaDao.updateMeta(
                meta.copy(
                    favorita = novoFavorita,
                    updatedAt = now,
                    revision = meta.revision + 1
                )
            )
            Result.success(novoFavorita)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun arquivarMeta(metaId: Long, arquivar: Boolean = true): Result<Boolean> {
        return try {
            val ownerUid = activeOwnerUid.value
            val now = System.currentTimeMillis()
            val meta = metaDao.getMetaById(metaId, ownerUid)
                ?: return Result.failure(NoSuchElementException("Meta não encontrada."))
            metaDao.updateMeta(
                meta.copy(
                    arquivada = arquivar,
                    updatedAt = now,
                    revision = meta.revision + 1
                )
            )
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun softDeleteMeta(metaId: Long): Result<Boolean> {
        return try {
            val ownerUid = activeOwnerUid.value
            val now = System.currentTimeMillis()
            val meta = metaDao.getMetaById(metaId, ownerUid)
                ?: return Result.failure(NoSuchElementException("Meta não encontrada."))
            metaDao.updateMeta(
                meta.copy(
                    excluida = true,
                    dataExclusao = now,
                    updatedAt = now,
                    revision = meta.revision + 1
                )
            )
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun restaurarMeta(metaId: Long): Result<Boolean> {
        return try {
            val ownerUid = activeOwnerUid.value
            val now = System.currentTimeMillis()
            val meta = metaDao.getMetaById(metaId, ownerUid)
                ?: return Result.failure(NoSuchElementException("Meta não encontrada."))
            metaDao.updateMeta(
                meta.copy(
                    excluida = false,
                    dataExclusao = null,
                    updatedAt = now,
                    revision = meta.revision + 1
                )
            )
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteMetaPermanente(metaId: Long): Result<Boolean> {
        return try {
            val ownerUid = activeOwnerUid.value
            val now = System.currentTimeMillis()
            database.withTransaction {
                val meta = metaDao.getMetaById(metaId, ownerUid)
                    ?: return@withTransaction Result.failure(
                        NoSuchElementException("Meta não encontrada.")
                    )

                if (meta.concluida) {
                    val conclusao =
                        conclusaoDao.getConclusaoByMetaId(metaId, ownerUid)
                    val pontosRemover =
                        conclusao?.pontosRecebidos ?: meta.pontos
                    if (conclusao != null) {
                        conclusaoDao.deleteConclusaoByMetaId(metaId, ownerUid, now)
                    }
                    val estudante =
                        estudanteDao.getEstudanteSync(1L, ownerUid)
                    if (estudante != null) {
                        estudanteDao.insertOrUpdate(
                            estudante.copy(
                                pontos = maxOf(0, estudante.pontos - pontosRemover),
                                updatedAt = now,
                                revision = estudante.revision + 1
                            )
                        )
                    }
                }

                subtarefaDao.deleteSubtarefasByMetaId(metaId)
                metaDao.deleteMetaPermanente(metaId, ownerUid)
                Result.success(true)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun emptyTrash(): Result<Boolean> {
        return try {
            val ownerUid = activeOwnerUid.value
            metaDao.emptyTrash(ownerUid)
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteMeta(metaId: Long): Result<Boolean> {
        return softDeleteMeta(metaId)
    }

    suspend fun duplicarMeta(metaId: Long): Result<Long> {
        return try {
            val ownerUid = activeOwnerUid.value
            val meta = metaDao.getMetaById(metaId, ownerUid)
                ?: return Result.failure(NoSuchElementException("Meta não encontrada."))
            val subtarefas = subtarefaDao.getSubtarefasForMeta(metaId)
            val now = System.currentTimeMillis()
            val novaMeta = meta.copy(
                id = 0L,
                titulo = "${meta.titulo} (cópia)",
                concluida = false,
                dataCriacao = now,
                dataConclusao = null,
                arquivada = false,
                excluida = false,
                dataExclusao = null,
                remoteId = "meta-${UUID.randomUUID()}",
                updatedAt = now,
                revision = 1
            )
            val newId = metaDao.insertMeta(novaMeta)
            if (subtarefas.isNotEmpty()) {
                val novasSubtarefas = subtarefas.map {
                    it.copy(id = 0L, metaId = newId, concluida = false)
                }
                subtarefaDao.insertSubtarefas(novasSubtarefas)
            }
            Result.success(newId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun adicionarSubtarefa(metaId: Long, titulo: String): Result<Long> {
        return try {
            val titleTrimmed = titulo.trim()
            if (titleTrimmed.isEmpty()) {
                return Result.failure(IllegalArgumentException("O título da subtarefa não pode ser vazio."))
            }
            val id = subtarefaDao.insertSubtarefa(
                SubtarefaEntity(metaId = metaId, titulo = titleTrimmed, concluida = false)
            )
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun alternarSubtarefa(subtarefaId: Long, metaId: Long): Result<Boolean> {
        return try {
            val subtarefas = subtarefaDao.getSubtarefasForMeta(metaId)
            val sub = subtarefas.find { it.id == subtarefaId }
                ?: return Result.failure(NoSuchElementException("Subtarefa não encontrada."))
            val novoEstado = !sub.concluida
            subtarefaDao.updateSubtarefa(sub.copy(concluida = novoEstado))
            Result.success(novoEstado)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteSubtarefa(subtarefaId: Long, metaId: Long): Result<Boolean> {
        return try {
            subtarefaDao.deleteSubtarefaById(subtarefaId)
            Result.success(true)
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

            val ownerUid = activeOwnerUid.value
            val metaExistente = metaDao.getMetaById(id, ownerUid)
                ?: return Result.failure(NoSuchElementException("Meta não encontrada."))
            val now = System.currentTimeMillis()
            metaDao.updateMeta(
                metaExistente.copy(
                    titulo = titleTrimmed,
                    descricao = descricao.trim(),
                    pontos = pontos,
                    recompensa = recompensa.trim(),
                    prioridade = prioridade.name,
                    categoria = categoria.ifBlank { "Geral" }.trim(),
                    prazo = prazo,
                    updatedAt = now,
                    revision = metaExistente.revision + 1
                )
            )
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun importarDadosLegados(ownerUid: String): Result<LegacyImportSummary> {
        val normalizedUid = ownerUid.trim()
        if (normalizedUid.isEmpty() || normalizedUid == LEGACY_OWNER_UID) {
            return Result.failure(IllegalArgumentException("UID inválido para importação."))
        }

        val existing = legacyMigrationDao.getByUid(normalizedUid)
        if (existing?.status == "IMPORTED" || existing?.status == "DECLINED") {
            return Result.failure(
                IllegalStateException("A decisão de migração já foi registrada.")
            )
        }

        return try {
            database.withTransaction {
                val legacyMetas = metaDao.getMetasByOwner(LEGACY_OWNER_UID)
                    .filter { !it.deleted && !isUnchangedSeedMeta(it) }

                val legacyConclusoes =
                    conclusaoDao.getConclusoesByOwner(LEGACY_OWNER_UID)
                        .filter { !it.deleted }

                val metaIdMap = mutableMapOf<Long, Long>()
                legacyMetas.forEach { legacyMeta ->
                    val now = System.currentTimeMillis()
                    val newId = metaDao.insertMeta(
                        legacyMeta.copy(
                            id = 0L,
                            ownerUid = normalizedUid,
                            remoteId = "meta-${UUID.randomUUID()}",
                            updatedAt = now,
                            revision = 1,
                            deleted = false
                        )
                    )
                    metaIdMap[legacyMeta.id] = newId
                }

                var conclusoesImportadas = 0
                legacyConclusoes.forEach { legacyConclusao ->
                    val newMetaId = metaIdMap[legacyConclusao.metaId]
                    if (newMetaId != null) {
                        val now = System.currentTimeMillis()
                        conclusaoDao.insertConclusao(
                            legacyConclusao.copy(
                                id = 0L,
                                metaId = newMetaId,
                                ownerUid = normalizedUid,
                                remoteId = "conclusao-${UUID.randomUUID()}",
                                updatedAt = now,
                                revision = 1,
                                deleted = false
                            )
                        )
                        conclusoesImportadas++
                    }
                }

                val legacyStudent =
                    estudanteDao.getEstudanteSync(1L, LEGACY_OWNER_UID)
                val points = legacyStudent?.pontos ?: 0
                if (legacyStudent != null) {
                    val now = System.currentTimeMillis()
                    estudanteDao.insertOrUpdate(
                        legacyStudent.copy(
                            ownerUid = normalizedUid,
                            updatedAt = now,
                            revision = 1,
                            deleted = false
                        )
                    )
                }

                legacyMigrationDao.insert(
                    LegacyMigrationEntity(
                        ownerUid = normalizedUid,
                        status = "IMPORTED",
                        migratedAt = System.currentTimeMillis()
                    )
                )

                Result.success(
                    LegacyImportSummary(
                        metasImportadas = legacyMetas.size,
                        conclusoesImportadas = conclusoesImportadas,
                        pontosImportados = points
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun naoImportarDadosLegados(ownerUid: String): Result<Boolean> {
        val normalizedUid = ownerUid.trim()
        if (normalizedUid.isEmpty() || normalizedUid == LEGACY_OWNER_UID) {
            return Result.failure(IllegalArgumentException("UID inválido para migração."))
        }
        return try {
            val existing = legacyMigrationDao.getByUid(normalizedUid)
            if (existing?.status == "IMPORTED" || existing?.status == "DECLINED") {
                return Result.failure(
                    IllegalStateException("A decisão de migração já foi registrada.")
                )
            }
            legacyMigrationDao.insert(
                LegacyMigrationEntity(
                    ownerUid = normalizedUid,
                    status = "DECLINED",
                    migratedAt = System.currentTimeMillis()
                )
            )
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getLegacyMigrationStatus(ownerUid: String): String? =
        legacyMigrationDao.getByUid(ownerUid)?.status

    private fun isUnchangedSeedMeta(meta: MetaEntity): Boolean {
        return when (meta.titulo) {
            "Revisar matemática" -> (
                meta.descricao == "Estudar equações do 2º grau e resolver 5 exercícios"
                    && meta.pontos == 20
                    && !meta.concluida
                    && meta.recompensa.isEmpty()
                )
            "Ler 10 páginas de história" -> (
                meta.descricao == "Leitura do capítulo sobre o Brasil Império"
                    && meta.pontos == 15
                    && !meta.concluida
                    && meta.recompensa.isEmpty()
                )
            else -> false
        }
    }
}
