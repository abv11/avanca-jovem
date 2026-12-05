package br.edu.ifpe.avancajovem.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation
import br.edu.ifpe.avancajovem.model.Meta

data class MetaWithSubtarefas(
    @Embedded val meta: MetaEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "metaId"
    )
    val subtarefas: List<SubtarefaEntity>
) {
    fun toDomain(): Meta {
        return meta.toDomain(subtarefas.map { it.toDomain() })
    }
}
