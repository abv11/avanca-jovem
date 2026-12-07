package br.edu.ifpe.avancajovem.ui.features.home

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.edu.ifpe.avancajovem.R
import br.edu.ifpe.avancajovem.model.PrioridadeMeta
import br.edu.ifpe.avancajovem.ui.components.EmptyState
import br.edu.ifpe.avancajovem.ui.components.ErrorMessage
import br.edu.ifpe.avancajovem.ui.components.MetaCard
import br.edu.ifpe.avancajovem.ui.components.PointsCard
import br.edu.ifpe.avancajovem.ui.components.ProgressCard
import br.edu.ifpe.avancajovem.ui.features.profile.ProfileDialog
import br.edu.ifpe.avancajovem.ui.theme.AmberAccent
import br.edu.ifpe.avancajovem.ui.theme.BluePrimary
import br.edu.ifpe.avancajovem.ui.theme.GreenSuccess
import br.edu.ifpe.avancajovem.ui.theme.RedError

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    userName: String = "Estudante",
    userEmail: String = "",
    canImportLegacy: Boolean = false,
    onImportLegacy: () -> Unit = {},
    onLogout: () -> Unit = {},
    onNavigateToCriarMeta: () -> Unit,
    onNavigateToDetalheMeta: (Long) -> Unit,
    onNavigateToLixeira: () -> Unit,
    onNavigateToArquivadas: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var showSortMenu by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }

    // Handle Snackbar for Undo delete
    LaunchedEffect(uiState) {
        if (uiState is UiState.Sucesso) {
            val state = uiState as UiState.Sucesso
            if (state.lastDeletedMetaId != null) {
                val result = snackbarHostState.showSnackbar(
                    message = "Meta '${state.lastDeletedMetaTitulo ?: ""}' movida para a lixeira",
                    actionLabel = "DESFAZER",
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) {
                    viewModel.desfazerExclusao()
                } else {
                    viewModel.clearUndoState()
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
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
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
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
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header with Lixeira and Arquivadas shortcuts
                    item {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Olá, $userName!",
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

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    // Profile button
                                    IconButton(onClick = { showProfileDialog = true }) {
                                        Icon(
                                            imageVector = Icons.Default.AccountCircle,
                                            contentDescription = "Meu Perfil",
                                            tint = BluePrimary,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }

                                    // Arquivadas button
                                    IconButton(onClick = onNavigateToArquivadas) {
                                        BadgedBox(
                                            badge = {
                                                if (state.arquivadasCount > 0) {
                                                    Badge(containerColor = BluePrimary) {
                                                        Text("${state.arquivadasCount}")
                                                    }
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Archive,
                                                contentDescription = "Metas Arquivadas",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    // Lixeira button
                                    IconButton(onClick = onNavigateToLixeira) {
                                        BadgedBox(
                                            badge = {
                                                if (state.lixeiraCount > 0) {
                                                    Badge(containerColor = RedError) {
                                                        Text("${state.lixeiraCount}")
                                                    }
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Lixeira",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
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
                            concluidas = state.totalConcluidas,
                            total = state.totalMetasAtivas
                        )
                    }

                    // Search Field
                    item {
                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = { viewModel.onSearchQueryChange(it) },
                            placeholder = { Text("Pesquisar metas por título...") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            trailingIcon = {
                                if (state.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                        Icon(
                                            imageVector = Icons.Default.Clear,
                                            contentDescription = "Limpar pesquisa"
                                        )
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BluePrimary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            singleLine = true
                        )
                    }

                    // Horizontal Filter & Sort Bar
                    item {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Sort Button Dropdown
                                Box {
                                    FilterChip(
                                        selected = true,
                                        onClick = { showSortMenu = true },
                                        label = { Text(state.ordenacao.label) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Sort,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = BluePrimary.copy(alpha = 0.12f),
                                            selectedLabelColor = BluePrimary
                                        )
                                    )

                                    DropdownMenu(
                                        expanded = showSortMenu,
                                        onDismissRequest = { showSortMenu = false }
                                    ) {
                                        OrdenacaoMeta.entries.forEach { ord ->
                                            DropdownMenuItem(
                                                text = { Text(ord.label) },
                                                onClick = {
                                                    showSortMenu = false
                                                    viewModel.onOrdenacaoChange(ord)
                                                }
                                            )
                                        }
                                    }
                                }

                                // Favorites Chip
                                FilterChip(
                                    selected = state.apenasFavoritas,
                                    onClick = { viewModel.onToggleApenasFavoritas() },
                                    label = { Text("Favoritas") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            tint = if (state.apenasFavoritas) AmberAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                )

                                // Situacao Chips
                                FiltroSituacao.entries.forEach { sit ->
                                    val isSelected = state.filtroSituacao == sit
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { viewModel.onFiltroSituacaoChange(sit) },
                                        label = { Text(sit.label) }
                                    )
                                }
                            }

                            // Second Row for Categories & Priorities
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp)
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Prioridade:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                FilterChip(
                                    selected = state.filtroPrioridade == null,
                                    onClick = { viewModel.onFiltroPrioridadeChange(null) },
                                    label = { Text("Todas") }
                                )

                                PrioridadeMeta.entries.forEach { prio ->
                                    FilterChip(
                                        selected = state.filtroPrioridade == prio,
                                        onClick = { viewModel.onFiltroPrioridadeChange(prio) },
                                        label = { Text(prio.label) }
                                    )
                                }

                                if (state.categoriasDisponiveis.isNotEmpty()) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Categoria:",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    FilterChip(
                                        selected = state.filtroCategoria == null,
                                        onClick = { viewModel.onFiltroCategoriaChange(null) },
                                        label = { Text("Todas") }
                                    )

                                    state.categoriasDisponiveis.forEach { cat ->
                                        FilterChip(
                                            selected = state.filtroCategoria.equals(cat, ignoreCase = true),
                                            onClick = { viewModel.onFiltroCategoriaChange(cat) },
                                            label = { Text(cat) }
                                        )
                                    }
                                }
                            }
                        }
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
                                text = if (state.searchQuery.isNotEmpty() || state.filtroSituacao != FiltroSituacao.TODAS || state.filtroPrioridade != null || state.filtroCategoria != null || state.apenasFavoritas)
                                    "Nenhuma meta em andamento atende aos filtros."
                                else
                                    "Nenhuma meta em andamento.",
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
                                        viewModel.deleteMeta(meta)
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
                                    },
                                    onToggleFavorita = { viewModel.toggleFavorita(meta.id) },
                                    onDuplicar = { viewModel.duplicarMeta(meta.id) },
                                    onArquivar = { viewModel.arquivarMeta(meta.id, true) },
                                    onExcluir = { viewModel.deleteMeta(meta) }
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
                                text = if (state.searchQuery.isNotEmpty() || state.filtroSituacao != FiltroSituacao.TODAS || state.filtroPrioridade != null || state.filtroCategoria != null || state.apenasFavoritas)
                                    "Nenhuma meta concluída atende aos filtros."
                                else
                                    "Nenhuma meta concluída ainda.",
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
                                        viewModel.deleteMeta(meta)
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
                                    },
                                    onToggleFavorita = { viewModel.toggleFavorita(meta.id) },
                                    onDuplicar = { viewModel.duplicarMeta(meta.id) },
                                    onArquivar = { viewModel.arquivarMeta(meta.id, true) },
                                    onExcluir = { viewModel.deleteMeta(meta) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showProfileDialog) {
        val currentPoints = (uiState as? UiState.Sucesso)?.estudante?.pontos ?: 0
        ProfileDialog(
            nome = userName,
            email = userEmail,
            pontos = currentPoints,
            canImportLegacy = canImportLegacy,
            onImportLegacy = onImportLegacy,
            onDismiss = { showProfileDialog = false },
            onLogout = {
                showProfileDialog = false
                onLogout()
            }
        )
    }
}
