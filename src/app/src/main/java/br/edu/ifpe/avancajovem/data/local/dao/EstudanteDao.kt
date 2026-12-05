package br.edu.ifpe.avancajovem.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import br.edu.ifpe.avancajovem.data.local.entity.EstudanteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EstudanteDao {
    @Query("SELECT * FROM estudante WHERE id = :id AND ownerUid = :ownerUid AND deleted = 0 LIMIT 1")
    fun getEstudanteFlow(id: Long, ownerUid: String): Flow<EstudanteEntity?>

    @Query("SELECT * FROM estudante WHERE id = :id AND ownerUid = :ownerUid LIMIT 1")
    suspend fun getEstudanteSync(id: Long, ownerUid: String): EstudanteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(estudante: EstudanteEntity)

    @Query("UPDATE estudante SET pontos = pontos + :pontosToAdd, updatedAt = :updatedAt, revision = revision + 1 WHERE id = :id AND ownerUid = :ownerUid")
    suspend fun addPontos(id: Long, ownerUid: String, pontosToAdd: Int, updatedAt: Long)
}
