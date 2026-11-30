package br.edu.ifpe.avancajovem.ui.features.home

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.edu.ifpe.avancajovem.R
import br.edu.ifpe.avancajovem.ui.components.EmptyState
import br.edu.ifpe.avancajovem.ui.components.ErrorMessage
import br.edu.ifpe.avancajovem.ui.components.MetaCard
import br.edu.ifpe.avancajovem.ui.components.PointsCard
import br.edu.ifpe.avancajovem.ui.components.ProgressCard
import br.edu.ifpe.avancajovem.ui.theme.BluePrimary
import br.edu.ifpe.avancajovem.ui.theme.GreenSuccess

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToCriarMeta: () -> Unit,
    onNavigateToDetalheMeta: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToCriarMeta,
                containerColor = BluePrimary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Criar nova meta"
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Criar meta",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    ) { innerPadding ->
        when (val state = uiState) {
            UiState.Carregando -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(color = BluePrimary)
                }
            }

            UiState.Vazio -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(bottom = 88.dp, start = 20.dp, end = 20.dp, top = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Olá, estudante!",
                                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Default.TrendingUp,
                                    contentDescription = null,
                                    tint = BluePrimary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "Pronto(a) para avançar hoje?",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    item {
                        EmptyState(
                            title = "Você ainda não possui metas.",
                            message = "Crie uma pequena meta e comece a avançar.",
                            buttonText = "Criar minha primeira meta",
                            onButtonClick = onNavigateToCriarMeta
                        )
                    }
                }
            }

            is UiState.Erro -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(bottom = 88.dp, start = 20.dp, end = 20.dp, top = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        ErrorMessage(
                            message = state.mensagem,
                            onDismiss = { viewModel.carregar() }
                        )
                    }
                }
            }

            is UiState.Sucesso -> {
                val estudante = state.estudante
                val metas = state.metas
                val metasEmAndamento = metas.filter { !it.concluida }
                val metasConcluidas = metas.filter { it.concluida }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(bottom = 88.dp, start = 20.dp, end = 20.dp, top = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Olá, estudante!",
                                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Default.TrendingUp,
                                    contentDescription = null,
                                    tint = BluePrimary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "Pronto(a) para avançar hoje?",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    item {
                        PointsCard(pontos = estudante.pontos)
                    }

                    item {
                        ProgressCard(
                            concluidas = metasConcluidas.size,
                            total = metas.size
                        )
                    }

                    // Seção 1: Metas em andamento
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Metas em andamento",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${metasEmAndamento.size}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = BluePrimary
                            )
                        }
                    }

                    if (metasEmAndamento.isEmpty()) {
                        item {
                            Text(
                                text = "Nenhuma meta em andamento.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    } else {
                        items(
                            items = metasEmAndamento,
                            key = { it.id }
                        ) { meta ->
                            val dismissState = rememberSwipeToDismissBoxState()
                            LaunchedEffect(dismissState.currentValue) {
                                when (dismissState.currentValue) {
                                    SwipeToDismissBoxValue.StartToEnd -> {
                                        onNavigateToDetalheMeta(meta.id)
                                        dismissState.reset()
                                    }
                                    SwipeToDismissBoxValue.EndToStart -> {
                                        viewModel.deleteMeta(meta.id)
                                    }
                                    SwipeToDismissBoxValue.Settled -> {}
                                }
                            }

                            SwipeToDismissBox(
                                state = dismissState,
                                enableDismissFromStartToEnd = true,
                                enableDismissFromEndToStart = true,
                                backgroundContent = {
                                    val backgroundColor = when (dismissState.dismissDirection) {
                                        SwipeToDismissBoxValue.StartToEnd -> BluePrimary
                                        SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.error
                                        SwipeToDismissBoxValue.Settled -> Color.Transparent
                                    }

                                    val alignment = when (dismissState.dismissDirection) {
                                        SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                                        SwipeToDismissBoxValue.EndToStart -> Alignment.CenterEnd
                                        SwipeToDismissBoxValue.Settled -> Alignment.CenterStart
                                    }

                                    val icon = when (dismissState.dismissDirection) {
                                        SwipeToDismissBoxValue.StartToEnd -> Icons.Default.Edit
                                        SwipeToDismissBoxValue.EndToStart -> Icons.Default.Delete
                                        SwipeToDismissBoxValue.Settled -> null
                                    }

                                    val contentDescription = when (dismissState.dismissDirection) {
                                        SwipeToDismissBoxValue.StartToEnd -> "Editar meta"
                                        SwipeToDismissBoxValue.EndToStart -> "Excluir meta"
                                        SwipeToDismissBoxValue.Settled -> null
                                    }

                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(backgroundColor)
                                            .padding(horizontal = 20.dp),
                                        contentAlignment = alignment
                                    ) {
                                        if (icon != null) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = contentDescription,
                                                tint = Color.White
                                            )
                                        }
                                    }
                                }
                            ) {
                                MetaCard(
                                    meta = meta,
                                    onClick = { onNavigateToDetalheMeta(meta.id) },
                                    onToggleConclusao = {
                                        viewModel.alternarConclusaoMeta(meta) { recompensa ->
                                            val mensagem = if (recompensa.isNotBlank()) {
                                                context.getString(R.string.msg_meta_concluida_com_recompensa, recompensa)
                                            } else {
                                                context.getString(R.string.msg_meta_concluida_sucesso)
                                            }
                                            Toast.makeText(context, mensagem, Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                )
                            }
                        }
                    }

                    // Seção 2: Metas concluídas
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Metas concluídas",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${metasConcluidas.size}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = GreenSuccess
                            )
                        }
                    }

                    if (metasConcluidas.isEmpty()) {
                        item {
                            Text(
                                text = "Nenhuma meta concluída ainda.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    } else {
                        items(
                            items = metasConcluidas,
                            key = { it.id }
                        ) { meta ->
                            val dismissState = rememberSwipeToDismissBoxState()
                            LaunchedEffect(dismissState.currentValue) {
                                when (dismissState.currentValue) {
                                    SwipeToDismissBoxValue.StartToEnd -> {
                                        onNavigateToDetalheMeta(meta.id)
                                        dismissState.reset()
                                    }
                                    SwipeToDismissBoxValue.EndToStart -> {
                                        viewModel.deleteMeta(meta.id)
                                    }
                                    SwipeToDismissBoxValue.Settled -> {}
                                }
                            }

                            SwipeToDismissBox(
                                state = dismissState,
                                enableDismissFromStartToEnd = true,
                                enableDismissFromEndToStart = true,
                                backgroundContent = {
                                    val backgroundColor = when (dismissState.dismissDirection) {
                                        SwipeToDismissBoxValue.StartToEnd -> BluePrimary
                                        SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.error
                                        SwipeToDismissBoxValue.Settled -> Color.Transparent
                                    }

                                    val alignment = when (dismissState.dismissDirection) {
                                        SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                                        SwipeToDismissBoxValue.EndToStart -> Alignment.CenterEnd
                                        SwipeToDismissBoxValue.Settled -> Alignment.CenterStart
                                    }

                                    val icon = when (dismissState.dismissDirection) {
                                        SwipeToDismissBoxValue.StartToEnd -> Icons.Default.Edit
                                        SwipeToDismissBoxValue.EndToStart -> Icons.Default.Delete
                                        SwipeToDismissBoxValue.Settled -> null
                                    }

                                    val contentDescription = when (dismissState.dismissDirection) {
                                        SwipeToDismissBoxValue.StartToEnd -> "Editar meta"
                                        SwipeToDismissBoxValue.EndToStart -> "Excluir meta"
                                        SwipeToDismissBoxValue.Settled -> null
                                    }

                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(backgroundColor)
                                            .padding(horizontal = 20.dp),
                                        contentAlignment = alignment
                                    ) {
                                        if (icon != null) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = contentDescription,
                                                tint = Color.White
                                            )
                                        }
                                    }
                                }
                            ) {
                                MetaCard(
                                    meta = meta,
                                    onClick = { onNavigateToDetalheMeta(meta.id) },
                                    onToggleConclusao = {
                                        viewModel.alternarConclusaoMeta(meta) { recompensa ->
                                            val mensagem = if (recompensa.isNotBlank()) {
                                                context.getString(R.string.msg_meta_concluida_com_recompensa, recompensa)
                                            } else {
                                                context.getString(R.string.msg_meta_concluida_sucesso)
                                            }
                                            Toast.makeText(context, mensagem, Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
