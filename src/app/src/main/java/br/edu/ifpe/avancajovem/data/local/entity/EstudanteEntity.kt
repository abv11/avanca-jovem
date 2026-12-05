package br.edu.ifpe.avancajovem.data.local.entity

import androidx.room.Entity
import br.edu.ifpe.avancajovem.data.local.LEGACY_OWNER_UID
import br.edu.ifpe.avancajovem.model.Estudante

@Entity(
    tableName = "estudante",
    primaryKeys = ["id", "ownerUid"]
)
data class EstudanteEntity(
    val id: Long = 1L,
    val nome: String,
    val pontos: Int,
    val ownerUid: String = LEGACY_OWNER_UID,
    val updatedAt: Long = 0L,
    val revision: Int = 1,
    val deleted: Boolean = false
) {
    fun toDomain(): Estudante = Estudante(
        id = id,
        nome = nome,
        pontos = pontos
    )

    companion object {
        fun fromDomain(estudante: Estudante, ownerUid: String = LEGACY_OWNER_UID): EstudanteEntity =
            EstudanteEntity(
                id = estudante.id,
                nome = estudante.nome,
                pontos = estudante.pontos,
                ownerUid = ownerUid
            )
    }
}
