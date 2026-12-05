package br.edu.ifpe.avancajovem.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "legacy_migration")
data class LegacyMigrationEntity(
    @PrimaryKey
    val ownerUid: String,
    val status: String,
    val migratedAt: Long
)
