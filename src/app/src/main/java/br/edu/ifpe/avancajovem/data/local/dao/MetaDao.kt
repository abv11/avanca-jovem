package br.edu.ifpe.avancajovem.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import br.edu.ifpe.avancajovem.data.local.entity.MetaEntity
import br.edu.ifpe.avancajovem.data.local.entity.MetaWithSubtarefas
import kotlinx.coroutines.flow.Flow

@Dao
interface MetaDao {
    @Transaction
    @Query("SELECT * FROM meta WHERE ownerUid = :ownerUid AND deleted = 0 AND arquivada = 0 AND excluida = 0 ORDER BY favorita DESC, id DESC")
    fun getAllMetasFlow(ownerUid: String): Flow<List<MetaWithSubtarefas>>

    @Transaction
    @Query("SELECT * FROM meta WHERE ownerUid = :ownerUid AND deleted = 0 AND arquivada = 1 AND excluida = 0 ORDER BY id DESC")
    fun getMetasArquivadasFlow(ownerUid: String): Flow<List<MetaWithSubtarefas>>

    @Transaction
    @Query("SELECT * FROM meta WHERE ownerUid = :ownerUid AND deleted = 0 AND excluida = 1 ORDER BY dataExclusao DESC, id DESC")
    fun getMetasLixeiraFlow(ownerUid: String): Flow<List<MetaWithSubtarefas>>

    @Transaction
    @Query("SELECT * FROM meta WHERE id = :id AND ownerUid = :ownerUid LIMIT 1")
    fun getMetaByIdFlow(id: Long, ownerUid: String): Flow<MetaWithSubtarefas?>

    @Query("SELECT * FROM meta WHERE id = :id AND ownerUid = :ownerUid LIMIT 1")
    suspend fun getMetaById(id: Long, ownerUid: String): MetaEntity?

    @Query("SELECT * FROM meta WHERE ownerUid = :ownerUid")
    suspend fun getMetasByOwner(ownerUid: String): List<MetaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeta(meta: MetaEntity): Long

    @Update
    suspend fun updateMeta(meta: MetaEntity)

    @Delete
    suspend fun deleteMeta(meta: MetaEntity)

    @Query("DELETE FROM meta WHERE id = :id AND ownerUid = :ownerUid")
    suspend fun deleteMetaPermanente(id: Long, ownerUid: String)

    @Query("DELETE FROM meta WHERE ownerUid = :ownerUid AND excluida = 1")
    suspend fun emptyTrash(ownerUid: String)

    @Query("SELECT COUNT(*) FROM meta")
    suspend fun countMetas(): Int

    @Query("SELECT COUNT(*) FROM meta WHERE ownerUid = :ownerUid")
    suspend fun countMetasByOwner(ownerUid: String): Int
}
