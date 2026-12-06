package br.edu.ifpe.avancajovem.data.repository

import androidx.room.withTransaction
import br.edu.ifpe.avancajovem.data.local.AppDatabase
import br.edu.ifpe.avancajovem.data.local.LEGACY_OWNER_UID
import br.edu.ifpe.avancajovem.data.local.entity.ConclusaoEntity
import br.edu.ifpe.avancajovem.data.local.entity.EstudanteEntity
import br.edu.ifpe.avancajovem.data.local.entity.LegacyMigrationEntity
import br.edu.ifpe.avancajovem.data.local.entity.MetaEntity
import br.edu.ifpe.avancajovem.data.local.entity.RecompensaEntity
import br.edu.ifpe.avancajovem.model.Conclusao
import br.edu.ifpe.avancajovem.model.Estudante
import br.edu.ifpe.avancajovem.model.HistoricoItem
import br.edu.ifpe.avancajovem.model.Meta
import br.edu.ifpe.avancajovem.model.Recompensa
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

data class LegacyImportSummary(
    val metasImportadas: Int,
    val conclusoesImportadas: Int,
    val pontosImportados: Int
)

@kotlinx.coroutines.ExperimentalCoroutinesApi
class AvancaJovemRepository(private val database: AppDatabase) {

    private val estudanteDao = database.estudanteDao()
    private val metaDao = database.metaDao()
    private val recompensaDao = database.recompensaDao()
    private val conclusaoDao = database.conclusaoDao()
    private val legacyMigrationDao = database.legacyMigrationDao()

    private val firestore = FirebaseFirestore.getInstance()
    private val repositoryScope = CoroutineScope(Dispatchers.IO)

    private val activeOwnerUid = MutableStateFlow(LEGACY_OWNER_UID)

    fun getActiveOwnerUid(): String = activeOwnerUid.value

    fun setActiveOwnerUid(ownerUid: String) {
        val normalizedUid = ownerUid.trim()
        activeOwnerUid.value = normalizedUid.ifEmpty { LEGACY_OWNER_UID }
        // Ao trocar de usuário, dispara sincronização remota opcional
        if (activeOwnerUid.value != LEGACY_OWNER_UID) {
            sincronizarComFirestore(activeOwnerUid.value)
        }
    }

    val estudanteFlow: Flow<Estudante> = activeOwnerUid.flatMapLatest { ownerUid ->
        estudanteDao.getEstudanteFlow(1L, ownerUid)
    }.map { entity ->
        entity?.toDomain() ?: Estudante(id = 1L, nome = "Estudante", pontos = 0)
    }

    val metasFlow: Flow<List<Meta>> = activeOwnerUid.flatMapLatest { ownerUid ->
        metaDao.getAllMetasFlow(ownerUid)
    }.map { list -> list.map { it.toDomain() } }

    fun getMetaByIdFlow(id: Long): Flow<Meta?> =
        activeOwnerUid.flatMapLatest { ownerUid ->
            metaDao.getMetaByIdFlow(id, ownerUid)
        }.map { it?.toDomain() }

    val recompensasFlow: Flow<List<Recompensa>> =
        recompensaDao.getAllRecompensasFlow().map { list ->
            list.map { it.toDomain() }
        }

    fun getRecompensasDisponiveisFlow(pontosEstudante: Int): Flow<List<Recompensa>> =
        recompensaDao.getRecompensasDisponiveisParaEstudante(pontosEstudante).map { list ->
            list.map { it.toDomain() }
        }
    
    val historicoFlow: Flow<List<HistoricoItem>> =
        activeOwnerUid.flatMapLatest { ownerUid ->
            conclusaoDao.getHistoricoFlow(ownerUid)
        }

    private fun getMetasCollection(ownerUid: String) =
        firestore.collection("users").document(ownerUid).collection("metas")

    private fun getConclusoesCollection(ownerUid: String) =
        firestore.collection("users").document(ownerUid).collection("conclusoes")

    suspend fun criarMeta(
        titulo: String,
        descricao: String,
        pontos: Int,
        recompensa: String = ""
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
            val remoteId = "meta-${UUID.randomUUID()}"
            val metaEntity = MetaEntity(
                titulo = titleTrimmed,
                descricao = descricao.trim(),
                pontos = pontos,
                concluida = false,
                recompensa = recompensa.trim(),
                ownerUid = ownerUid,
                remoteId = remoteId,
                updatedAt = now,
                revision = 1,
                deleted = false
            )
            val insertedId = metaDao.insertMeta(metaEntity)
            
            // Sincroniza com o Firestore em background
            if (ownerUid != LEGACY_OWNER_UID) {
                repositoryScope.launch {
                    try {
                        getMetasCollection(ownerUid).document(remoteId).set(metaEntity).await()
                    } catch (_: Exception) {}
                }
            }

            Result.success(insertedId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun alternarConclusaoMeta(metaId: Long): Result<Boolean> {
        return try {
            val ownerUid = activeOwnerUid.value
            val now = System.currentTimeMillis()
            val result = database.withTransaction {
                val metaEntity = metaDao.getMetaById(metaId, ownerUid)
                    ?: return@withTransaction Result.failure(NoSuchElementException("Meta não encontrada."))

                val novoEstado = !metaEntity.concluida
                val metaAtualizada = metaEntity.copy(
                    concluida = novoEstado,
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
                    val conclusaoExistente = conclusaoDao.getConclusaoByMetaId(metaId, ownerUid)
                    if (conclusaoExistente == null || conclusaoExistente.deleted) {
                        val conclusaoRemoteId = "conclusao-${UUID.randomUUID()}"
                        val conclusao = ConclusaoEntity(
                            metaId = metaId,
                            dataConclusao = now,
                            pontosRecebidos = metaEntity.pontos,
                            ownerUid = ownerUid,
                            remoteId = conclusaoRemoteId,
                            updatedAt = now,
                            revision = 1,
                            deleted = false
                        )
                        conclusaoDao.insertConclusao(conclusao)
                        estudanteDao.addPontos(1L, ownerUid, metaEntity.pontos, now)
                    }
                } else {
                    val conclusaoExistente = conclusaoDao.getConclusaoByMetaId(metaId, ownerUid)
                    val pontosRemover = conclusaoExistente?.pontosRecebidos ?: metaEntity.pontos
                    if (conclusaoExistente != null) {
                        conclusaoDao.deleteConclusaoByMetaId(metaId, ownerUid, now)
                    }
                    val estudanteAtual = estudanteDao.getEstudanteSync(1L, ownerUid)
                    val novoSaldo = maxOf(0, (estudanteAtual?.pontos ?: 0) - pontosRemover)
                    estudanteDao.insertOrUpdate(
                        (estudanteAtual ?: EstudanteEntity(id = 1L, nome = "Estudante", pontos = 0, ownerUid = ownerUid)).copy(
                            pontos = novoSaldo,
                            updatedAt = now,
                            revision = (estudanteAtual?.revision ?: 0) + 1
                        )
                    )
                }
                Result.success(novoEstado)
            }

            // Sincroniza com Firestore
            if (ownerUid != LEGACY_OWNER_UID && result.isSuccess) {
                repositoryScope.launch {
                    try {
                        val meta = metaDao.getMetaById(metaId, ownerUid)
                        if (meta != null) {
                            getMetasCollection(ownerUid).document(meta.remoteId).set(meta).await()
                        }
                    } catch (_: Exception) {}
                }
            }

            result
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun concluirMeta(metaId: Long): Result<Boolean> {
        return alternarConclusaoMeta(metaId)
    }

    suspend fun deleteMeta(metaId: Long): Result<Boolean> {
        return try {
            val ownerUid = activeOwnerUid.value
            val now = System.currentTimeMillis()
            var remoteIdToSync = ""
            val result = database.withTransaction {
                val meta = metaDao.getMetaById(metaId, ownerUid)
                    ?: return@withTransaction Result.failure(NoSuchElementException("Meta não encontrada."))

                remoteIdToSync = meta.remoteId
                if (meta.concluida) {
                    val conclusao = conclusaoDao.getConclusaoByMetaId(metaId, ownerUid)
                    val pontosRemover = conclusao?.pontosRecebidos ?: meta.pontos
                    if (conclusao != null) {
                        conclusaoDao.deleteConclusaoByMetaId(metaId, ownerUid, now)
                    }
                    val estudante = estudanteDao.getEstudanteSync(1L, ownerUid)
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

                val metaDeletada = meta.copy(
                    deleted = true,
                    updatedAt = now,
                    revision = meta.revision + 1
                )
                metaDao.updateMeta(metaDeletada)
                Result.success(true)
            }

            if (ownerUid != LEGACY_OWNER_UID && remoteIdToSync.isNotEmpty()) {
                repositoryScope.launch {
                    try {
                        val meta = metaDao.getMetaById(metaId, ownerUid)
                        if (meta != null) {
                            getMetasCollection(ownerUid).document(remoteIdToSync).set(meta).await()
                        }
                    } catch (_: Exception) {}
                }
            }

            result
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
            Result.success(recompensaDao.insertRecompensa(entity))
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

            val ownerUid = activeOwnerUid.value
            val metaExistente = metaDao.getMetaById(id, ownerUid)
                ?: return Result.failure(NoSuchElementException("Meta não encontrada."))
            val now = System.currentTimeMillis()
            val metaAtualizada = metaExistente.copy(
                titulo = titleTrimmed,
                descricao = descricao.trim(),
                pontos = pontos,
                recompensa = recompensa.trim(),
                updatedAt = now,
                revision = metaExistente.revision + 1
            )
            metaDao.updateMeta(metaAtualizada)

            if (ownerUid != LEGACY_OWNER_UID) {
                repositoryScope.launch {
                    try {
                        getMetasCollection(ownerUid).document(metaAtualizada.remoteId).set(metaAtualizada).await()
                    } catch (_: Exception) {}
                }
            }

            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun sincronizarComFirestore(ownerUid: String) {
        repositoryScope.launch {
            try {
                val snapshot = getMetasCollection(ownerUid).get().await()
                for (doc in snapshot.documents) {
                    val remoteMeta = doc.toObject(MetaEntity::class.java)
                    if (remoteMeta != null) {
                        val localMeta = metaDao.getMetaByRemoteId(remoteMeta.remoteId, ownerUid)
                        if (localMeta == null) {
                            metaDao.insertMeta(remoteMeta.copy(id = 0L, ownerUid = ownerUid))
                        } else if (remoteMeta.updatedAt > localMeta.updatedAt) {
                            metaDao.updateMeta(remoteMeta.copy(id = localMeta.id, ownerUid = ownerUid))
                        }
                    }
                }
            } catch (_: Exception) {}
        }
    }

    suspend fun importarDadosLegados(ownerUid: String): Result<LegacyImportSummary> {
        val normalizedUid = ownerUid.trim()
        if (normalizedUid.isEmpty() || normalizedUid == LEGACY_OWNER_UID) {
            return Result.failure(IllegalArgumentException("UID inválido para importação."))
        }

        val existing = legacyMigrationDao.getByUid(normalizedUid)
        if (existing?.status == "IMPORTED" || existing?.status == "DECLINED") {
            return Result.failure(IllegalStateException("A decisão de migração já foi registrada."))
        }

        return try {
            database.withTransaction {
                val legacyMetas = metaDao.getMetasByOwner(LEGACY_OWNER_UID)
                    .filter { !it.deleted && !isUnchangedSeedMeta(it) }

                val legacyConclusoes = conclusaoDao.getConclusoesByOwner(LEGACY_OWNER_UID)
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

                val legacyStudent = estudanteDao.getEstudanteSync(1L, LEGACY_OWNER_UID)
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
                return Result.failure(IllegalStateException("A decisão de migração já foi registrada."))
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