package br.edu.ifpe.avancajovem.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import br.edu.ifpe.avancajovem.data.local.LEGACY_OWNER_UID
import br.edu.ifpe.avancajovem.model.Meta
import br.edu.ifpe.avancajovem.model.PrioridadeMeta
import br.edu.ifpe.avancajovem.model.Subtarefa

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
    val favorita: Boolean = false,
    val prioridade: String = "MEDIA",
    val categoria: String = "Geral",
    val prazo: Long? = null,
    val dataCriacao: Long = System.currentTimeMillis(),
    val dataConclusao: Long? = null,
    val arquivada: Boolean = false,
    val excluida: Boolean = false,
    val dataExclusao: Long? = null,
    val ownerUid: String = LEGACY_OWNER_UID,
    val remoteId: String = "",
    val updatedAt: Long = 0L,
    val revision: Int = 1,
    val deleted: Boolean = false
) {
    fun toDomain(subtarefas: List<Subtarefa> = emptyList()): Meta = Meta(
        id = id,
        titulo = titulo,
        descricao = descricao,
        pontos = pontos,
        concluida = concluida,
        recompensa = recompensa,
        favorita = favorita,
        prioridade = try { PrioridadeMeta.valueOf(prioridade) } catch (_: Exception) { PrioridadeMeta.MEDIA },
        categoria = categoria,
        prazo = prazo,
        dataCriacao = if (dataCriacao == 0L) System.currentTimeMillis() else dataCriacao,
        dataConclusao = dataConclusao,
        arquivada = arquivada,
        excluida = excluida,
        dataExclusao = dataExclusao,
        subtarefas = subtarefas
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
            favorita = meta.favorita,
            prioridade = meta.prioridade.name,
            categoria = meta.categoria,
            prazo = meta.prazo,
            dataCriacao = meta.dataCriacao,
            dataConclusao = meta.dataConclusao,
            arquivada = meta.arquivada,
            excluida = meta.excluida,
            dataExclusao = meta.dataExclusao,
            ownerUid = ownerUid,
            remoteId = remoteId
        )
    }
}
