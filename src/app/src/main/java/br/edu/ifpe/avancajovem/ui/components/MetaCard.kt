package br.edu.ifpe.avancajovem.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifpe.avancajovem.model.Meta
import br.edu.ifpe.avancajovem.model.PrioridadeMeta
import br.edu.ifpe.avancajovem.ui.theme.AmberAccent
import br.edu.ifpe.avancajovem.ui.theme.BluePrimary
import br.edu.ifpe.avancajovem.ui.theme.GreenSuccess
import br.edu.ifpe.avancajovem.ui.theme.GreenSuccessBackground
import br.edu.ifpe.avancajovem.ui.theme.RedError
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MetaCard(
    meta: Meta,
    onClick: () -> Unit,
    onToggleConclusao: () -> Unit = {},
    onToggleFavorita: () -> Unit = {},
    onDuplicar: (() -> Unit)? = null,
    onArquivar: (() -> Unit)? = null,
    onExcluir: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var showMenu by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = when {
                meta.concluida -> GreenSuccessBackground
                meta.atrasada -> RedError.copy(alpha = 0.06f)
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header Row: Category chip, Priority chip, Prazo warning, Favorite & Menu
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    // Categoria Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(BluePrimary.copy(alpha = 0.1f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = meta.categoria,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = BluePrimary
                        )
                    }

                    // Prioridade Badge
                    val (prioridadeColor, prioridadeBg) = when (meta.prioridade) {
                        PrioridadeMeta.ALTA -> RedError to RedError.copy(alpha = 0.12f)
                        PrioridadeMeta.MEDIA -> AmberAccent to AmberAccent.copy(alpha = 0.15f)
                        PrioridadeMeta.BAIXA -> Color(0xFF6B7280) to Color(0xFFF3F4F6)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(prioridadeBg)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Prioridade ${meta.prioridade.label}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = prioridadeColor
                        )
                    }

                    // Atrasada Warning
                    if (meta.atrasada) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(RedError.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = RedError,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "Atrasada",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = RedError
                            )
                        }
                    }
                }

                // Favorite & Actions Menu
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onToggleFavorita,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (meta.favorita) Icons.Default.Star else Icons.Outlined.StarOutline,
                            contentDescription = if (meta.favorita) "Remover dos favoritos" else "Favoritar meta",
                            tint = if (meta.favorita) AmberAccent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    if (onDuplicar != null || onArquivar != null || onExcluir != null) {
                        Box {
                            IconButton(
                                onClick = { showMenu = true },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Mais opções",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false }
                            ) {
                                if (onDuplicar != null) {
                                    DropdownMenuItem(
                                        text = { Text("Duplicar") },
                                        leadingIcon = { Icon(Icons.Default.ContentCopy, contentDescription = null) },
                                        onClick = {
                                            showMenu = false
                                            onDuplicar()
                                        }
                                    )
                                }
                                if (onArquivar != null) {
                                    DropdownMenuItem(
                                        text = { Text(if (meta.arquivada) "Desarquivar" else "Arquivar") },
                                        leadingIcon = { Icon(Icons.Default.Archive, contentDescription = null) },
                                        onClick = {
                                            showMenu = false
                                            onArquivar()
                                        }
                                    )
                                }
                                if (onExcluir != null) {
                                    DropdownMenuItem(
                                        text = { Text("Excluir", color = RedError) },
                                        leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = RedError) },
                                        onClick = {
                                            showMenu = false
                                            onExcluir()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Main Content Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Toggle Conclusão Checkbox Box
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (meta.concluida) GreenSuccess.copy(alpha = 0.2f)
                            else BluePrimary.copy(alpha = 0.1f)
                        )
                        .clickable { onToggleConclusao() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (meta.concluida) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = if (meta.concluida) "Desconcluir meta" else "Concluir meta",
                        tint = if (meta.concluida) GreenSuccess else BluePrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Title, Desc, Reward, Prazo
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = meta.titulo,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            textDecoration = if (meta.concluida) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        color = if (meta.concluida) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (meta.descricao.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = meta.descricao,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                textDecoration = if (meta.concluida) TextDecoration.LineThrough else TextDecoration.None
                            ),
                            color = if (meta.concluida) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (meta.recompensa.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CardGiftcard,
                                contentDescription = null,
                                tint = if (meta.concluida) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f) else BluePrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = meta.recompensa,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Medium,
                                    textDecoration = if (meta.concluida) TextDecoration.LineThrough else TextDecoration.None
                                ),
                                color = if (meta.concluida) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f) else BluePrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (meta.prazo != null) {
                        val sdf = remember { SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")) }
                        val prazoFormatted = sdf.format(Date(meta.prazo))
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Event,
                                contentDescription = null,
                                tint = if (meta.atrasada) RedError else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Prazo: $prazoFormatted",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (meta.atrasada) RedError else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Subtasks Progress Bar (if subtarefas present)
            if (meta.subtarefas.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                val completedSub = meta.subtarefas.count { it.concluida }
                val totalSub = meta.subtarefas.size
                val percent = meta.progressoPercentual

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Subtarefas: $completedSub de $totalSub",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "$percent%",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = BluePrimary
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { percent / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (percent == 100) GreenSuccess else BluePrimary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Footer Badges: Status & Points
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Status Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (meta.concluida) GreenSuccess.copy(alpha = 0.15f)
                            else Color(0xFFF3F4F6)
                        )
                        .clickable { onToggleConclusao() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (meta.concluida) "✓ Concluída" else "○ Pendente",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (meta.concluida) GreenSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Points Tag
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(AmberAccent.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = AmberAccent,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "+${meta.pontos} pontos",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = AmberAccent
                    )
                }
            }
        }
    }
}
