# Planejamento Técnico — Gerenciamento de Recompensas do Avança Jovem

Este documento detalha a estratégia para implementar as operações de CRUD (Criar, Ler, Atualizar e Deletar) na funcionalidade de recompensas, respeitando a arquitetura MVI/MVVM e a persistência local com Room já estabelecidas no projeto.

## 1. Diagnóstico Atual

Atualmente, o sistema de recompensas do **Avança Jovem** funciona de forma estática:
- **Persistência:** Existe a tabela `recompensa` no Room, mas os dados são inseridos apenas via *seed* na criação do banco (`AppDatabase.kt`).
- **Repositório:** O `AvancaJovemRepository` apenas expõe a lista via `recompensasFlow`, sem métodos de escrita.
- **Interface:** A `RecompensasScreen.kt` é exclusivamente de visualização, listando as recompensas fixas e comparando com os pontos atuais do estudante.
- **Limitação:** Não há interface ou lógica para o usuário adicionar, editar ou remover seus próprios incentivos.

## 2. Análise da Arquitetura e Interface

### 2.1. Componentes Identificados
- **Modelo:** `Recompensa.kt` (data class com `id`, `nome`, `descricao`, `pontosNecessarios`).
- **Persistência:** `RecompensaEntity.kt` e `RecompensaDao.kt`.
- **UI:** `RecompensasScreen` e `RecompensasViewModel`.
- **Componentes Reutilizáveis:** `RewardCard`, `PointsCard`, `EmptyState` e `ErrorMessage`.

## 3. Planejamento da Implementação

### 3.1. Persistência e Dados (DAO & Repository)
Será necessário evoluir o `RecompensaDao` e o `AvancaJovemRepository` para suportar operações de escrita.

- **RecompensaDao:**
    - `@Insert(onConflict = OnConflictStrategy.REPLACE)` para criação/edição.
    - `@Delete` para remoção.
- **AvancaJovemRepository:**
    - Métodos `upsertRecompensa(recompensa: Recompensa)` e `deleteRecompensa(recompensa: Recompensa)`.
    - Implementação de blocos `try-catch` para garantir a resiliência conforme as diretrizes do projeto.

### 3.2. Lógica de Negócio (ViewModel)
O `RecompensasViewModel` será expandido para gerenciar o estado do formulário:
- Estado para controlar a exibição do diálogo de cadastro/edição.
- Funções para validar campos (Nome não vazio, pontos > 0).
- Tratamento de estados de erro via `errorMessage`.

### 3.3. Interface e Experiência do Usuário (UI)
- **Adicionar:** Inclusão de um `FloatingActionButton` (ícone de presente/adicionar) na `RecompensasScreen`.
- **Formulário:** Um `AlertDialog` contendo `OutlinedTextFields` para Nome, Descrição e Pontos.
- **Edição/Exclusão:** Adição de ícones de ação (lápis e lixeira) no componente `RewardCard`.
- **Confirmação:** Um diálogo de confirmação antes da exclusão efetiva para evitar perdas acidentais.

## 4. Validações e Regras
- **Campos Obrigatórios:** O botão "Salvar" só será habilitado se o nome e a pontuação forem válidos.
- **Consistência:** A edição usará o mesmo `id` da entidade para garantir a atualização em vez de duplicar o registro.
- **Integridade:** As recompensas originais do sistema (*seed*) poderão ser editadas ou removidas pelo usuário para total personalização.

## 5. Arquivos Envolvidos
1. `src/.../data/local/dao/RecompensaDao.kt` (Adição de métodos CRUD).
2. `src/.../data/repository/AvancaJovemRepository.kt` (Exposição dos métodos CRUD).
3. `src/.../ui/features/recompensas/RecompensasViewModel.kt` (Lógica de gerenciamento e estados).
4. `src/.../ui/features/recompensas/RecompensasScreen.kt` (Interface de usuário).
5. `src/.../ui/components/RewardCard.kt` (Inclusão de botões de ação).

## 6. Riscos e Mitigação
- **Conflito de ID:** Garantir que novas recompensas usem `id = 0L` para que o Room gere o ID automático.
- **Feedback ao Usuário:** Assegurar que após salvar ou deletar, o `LazyColumn` seja atualizado automaticamente via observação do `recompensasFlow`.

## 7. Ordem de Execução Recomendada
1. Atualizar **DAO** com métodos de Inserção, Atualização e Deleção.
2. Atualizar **Repository** para incluir as chamadas seguras ao banco.
3. Adicionar lógica de CRUD no **ViewModel**.
4. Implementar o Diálogo de Formulário na **UI**.
5. Adicionar botões de ação e confirmação na **Screen/Cards**.
6. Validar fluxo completo de persistência.

---
**Nota:** Este plano segue as diretrizes do `AGENTS.md`, mantendo o aplicativo 100% offline e utilizando Room para persistência.
