package br.edu.ifpe.avancajovem.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import br.edu.ifpe.avancajovem.data.local.entity.SubtarefaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SubtarefaDao {
    @Query("SELECT * FROM subtarefa WHERE metaId = :metaId ORDER BY id ASC")
    fun getSubtarefasForMetaFlow(metaId: Long): Flow<List<SubtarefaEntity>>

    @Query("SELECT * FROM subtarefa WHERE metaId = :metaId ORDER BY id ASC")
    suspend fun getSubtarefasForMeta(metaId: Long): List<SubtarefaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubtarefa(subtarefa: SubtarefaEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubtarefas(subtarefas: List<SubtarefaEntity>)

    @Update
    suspend fun updateSubtarefa(subtarefa: SubtarefaEntity)

    @Delete
    suspend fun deleteSubtarefa(subtarefa: SubtarefaEntity)

    @Query("DELETE FROM subtarefa WHERE id = :id")
    suspend fun deleteSubtarefaById(id: Long)

    @Query("DELETE FROM subtarefa WHERE metaId = :metaId")
    suspend fun deleteSubtarefasByMetaId(metaId: Long)
}
