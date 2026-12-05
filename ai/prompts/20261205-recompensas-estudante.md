# Registro de Prompt — Recompensas Disponíveis por Estudante

- **Data:** 05/12/2026
- **Branch:** `recompensas-estudante`
- **Responsável:** LuizzHrnq 

## Objetivo
Filtrar a listagem de recompensas no aplicativo **Avança Jovem** para exibir apenas os itens cujo valor em pontos seja menor ou igual ao saldo atual do estudante logado, mantendo a arquitetura MVVM e a reatividade com Kotlin Flow.

## Prompt Utilizado
> "Preciso implementar a funcionalidade de listagem de recompensas disponíveis por estudante no projeto Android Avança Jovem (Kotlin, Room, MVVM e Coroutines Flow). O sistema deve consultar o saldo de pontos do estudante logado e filtrar no banco de dados apenas as recompensas cujo valor em pontos seja menor ou igual ao saldo do aluno, atualizando a tela reativamente."

## Alterações Realizadas
- **`RecompensaDao.kt`**: Adicionada consulta `@Query` (`getRecompensasDisponiveisParaEstudante`) filtrando `pontosNecessarios <= :pontosEstudante`.
- **`AvancaJovemRepository.kt`**: Criado o método `getRecompensasDisponiveisFlow(pontosEstudante: Int)` para expor os dados filtrados convertidos para o domínio.
- **`RecompensasViewModel.kt`**: Atualizado o fluxo de estado com `flatMapLatest` para observar os pontos do estudante e atualizar a lista de recompensas automaticamente.