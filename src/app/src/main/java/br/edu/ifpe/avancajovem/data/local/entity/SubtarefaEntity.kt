package br.edu.ifpe.avancajovem.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import br.edu.ifpe.avancajovem.model.Subtarefa

@Entity(
    tableName = "subtarefa",
    foreignKeys = [
        ForeignKey(
            entity = MetaEntity::class,
            parentColumns = ["id"],
            childColumns = ["metaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["metaId"])]
)
data class SubtarefaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val metaId: Long,
    val titulo: String,
    val concluida: Boolean = false
) {
    fun toDomain(): Subtarefa = Subtarefa(
        id = id,
        metaId = metaId,
        titulo = titulo,
        concluida = concluida
    )

    companion object {
        fun fromDomain(subtarefa: Subtarefa, metaId: Long): SubtarefaEntity = SubtarefaEntity(
            id = subtarefa.id,
            metaId = metaId,
            titulo = subtarefa.titulo,
            concluida = subtarefa.concluida
        )
    }
}
