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
    @Query("SELECT * FROM meta WHERE excluida = 0 AND arquivada = 0 ORDER BY id DESC")
    fun getActiveMetasFlow(): Flow<List<MetaWithSubtarefas>>

    @Transaction
    @Query("SELECT * FROM meta WHERE excluida = 0 AND arquivada = 1 ORDER BY id DESC")
    fun getArquivadasMetasFlow(): Flow<List<MetaWithSubtarefas>>

    @Transaction
    @Query("SELECT * FROM meta WHERE excluida = 1 ORDER BY dataExclusao DESC")
    fun getLixeiraMetasFlow(): Flow<List<MetaWithSubtarefas>>

    @Transaction
    @Query("SELECT * FROM meta WHERE id = :id LIMIT 1")
    fun getMetaByIdFlow(id: Long): Flow<MetaWithSubtarefas?>

    @Transaction
    @Query("SELECT * FROM meta WHERE id = :id LIMIT 1")
    suspend fun getMetaById(id: Long): MetaWithSubtarefas?

    @Query("SELECT * FROM meta WHERE id = :id LIMIT 1")
    suspend fun getMetaEntityById(id: Long): MetaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeta(meta: MetaEntity): Long

    @Update
    suspend fun updateMeta(meta: MetaEntity)

    @Delete
    suspend fun deleteMeta(meta: MetaEntity)

    @Query("DELETE FROM meta WHERE id = :id")
    suspend fun deleteMetaById(id: Long)

    @Query("DELETE FROM meta WHERE excluida = 1")
    suspend fun emptyTrash()

    @Query("SELECT COUNT(*) FROM meta")
    suspend fun countMetas(): Int
}
