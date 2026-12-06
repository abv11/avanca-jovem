package br.edu.ifpe.avancajovem.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import br.edu.ifpe.avancajovem.data.local.entity.LegacyMigrationEntity

@Dao
interface LegacyMigrationDao {
    @Query("SELECT * FROM legacy_migration WHERE ownerUid = :ownerUid LIMIT 1")
    suspend fun getByUid(ownerUid: String): LegacyMigrationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: LegacyMigrationEntity)
}
