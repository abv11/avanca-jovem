package br.edu.ifpe.avancajovem.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index
import br.edu.ifpe.avancajovem.data.local.LEGACY_OWNER_UID
import br.edu.ifpe.avancajovem.model.Meta

@Entity(
    tableName = "meta",
    indices = [
        Index(value = ["ownerUid"], name = "index_meta_ownerUid"),
        Index(value = ["remoteId"], name = "index_meta_remoteId")
    ]
)
data class MetaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val titulo: String,
    val descricao: String,
    val pontos: Int,
    val concluida: Boolean,
    val recompensa: String = "",
    val ownerUid: String = LEGACY_OWNER_UID,
    val remoteId: String = "",
    val updatedAt: Long = 0L,
    val revision: Int = 1,
    val deleted: Boolean = false
) {
    fun toDomain(): Meta = Meta(
        id = id,
        titulo = titulo,
        descricao = descricao,
        pontos = pontos,
        concluida = concluida,
        recompensa = recompensa
    )

    companion object {
        fun fromDomain(
            meta: Meta,
            ownerUid: String = LEGACY_OWNER_UID,
            remoteId: String = ""
        ): MetaEntity = MetaEntity(
            id = meta.id,
            titulo = meta.titulo,
            descricao = meta.descricao,
            pontos = meta.pontos,
            concluida = meta.concluida,
            recompensa = meta.recompensa,
            ownerUid = ownerUid,
            remoteId = remoteId
        )
    }
}
