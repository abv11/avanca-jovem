# RELATÓRIO DE APRIMORAMENTO COMPLETO DO MÓDULO DE METAS — AVANÇA JOVEM

**Data:** 30/11/2026  
**Módulo:** Gerenciamento de Metas  
**Status:** Implementação realizada

## 1. Visão geral

Foi realizado o aprimoramento completo do módulo de metas do Avança Jovem, contemplando funcionalidades de gerenciamento, segurança, organização, acompanhamento e integridade da pontuação.

A arquitetura existente foi preservada e expandida, utilizando Jetpack Compose, Room, Coroutines/Flow, Repository e ViewModels.

## 2. Arquivos modificados e criados

### 2.1. Novos arquivos

1. `model/PrioridadeMeta.kt`: enumeração dos níveis de prioridade (BAIXA, MEDIA e ALTA).
2. `model/Subtarefa.kt`: modelo de domínio para subtarefas.
3. `data/local/entity/SubtarefaEntity.kt`: entidade Room para armazenamento de subtarefas, com chave estrangeira `metaId` e exclusão em cascata.
4. `data/local/entity/MetaWithSubtarefas.kt`: relacionamento `@Embedded` / `@Relation` para carregar metas e subtarefas.
5. `data/local/dao/SubtarefaDao.kt`: DAO para operações CRUD de subtarefas.
6. `ui/features/lixeira/LixeiraViewModel.kt` e `LixeiraScreen.kt`: tela e ViewModel da lixeira, com restauração e exclusão permanente.
7. `ui/features/arquivadas/ArquivadasViewModel.kt` e `ArquivadasScreen.kt`: tela e ViewModel de metas arquivadas.
8. `test/java/.../MetaModuleTest.kt`: testes unitários do módulo de metas.

### 2.2. Arquivos atualizados

1. `model/Meta.kt`: inclusão de prioridade, categoria, prazo, data de criação, data de conclusão, arquivamento, exclusão, favoritos, subtarefas e propriedades calculadas de atraso e progresso.
2. `data/local/entity/MetaEntity.kt`: inclusão das novas colunas e atualização dos métodos de conversão `toDomain()` e `fromDomain()`.
3. `data/local/dao/MetaDao.kt`: consultas para metas ativas, arquivadas, excluídas, atualização de estados e contagem.
4. `data/local/AppDatabase.kt`: atualização da versão do banco e implementação da migração `MIGRATION_1_2`.
5. `data/repository/AvancaJovemRepository.kt`: operações transacionais para conclusão, exclusão lógica, restauração, duplicação, arquivamento, favoritos e gerenciamento de subtarefas.
6. `ui/features/home/UiState.kt`, `HomeViewModel.kt` e `HomeScreen.kt`: pesquisa, filtros, ordenação, atalhos para lixeira e arquivadas e opção de desfazer exclusão por Snackbar.
7. `ui/features/meta/CriarMetaViewModel.kt` e `CriarMetaScreen.kt`: seleção de categoria, prioridade, prazo e criação dinâmica de subtarefas.
8. `ui/features/meta/DetalheMetaViewModel.kt` e `DetalheMetaScreen.kt`: progresso individual, prazos, alertas, subtarefas interativas e ações de gerenciamento.
9. `ui/components/MetaCard.kt`: refinamento visual com indicadores de categoria, prioridade, atraso, progresso, favoritos e ações rápidas.
10. `ui/navigation/NavTarget.kt` e `AppNavHost.kt`: inclusão das rotas `Lixeira` e `Arquivadas`.

## 3. Funcionalidades implementadas

### 3.1. Gerenciamento e segurança

- **Lixeira de metas:** exclusão lógica por meio do campo `excluida`.
- **Desfazer exclusão:** Snackbar com a ação DESFAZER.
- **Restauração:** possibilidade de recuperar metas excluídas.
- **Exclusão permanente:** remoção definitiva mediante confirmação.
- **Esvaziamento da lixeira:** exclusão permanente de todos os registros armazenados nela.
- **Duplicação:** criação de uma cópia independente, com o título original acrescido de "(Cópia)", mantendo informações relevantes, mas iniciando como pendente e sem duplicar pontos.
- **Arquivamento:** possibilidade de arquivar e desarquivar metas.

### 3.2. Organização

- Favoritar metas.
- Definir prioridades: baixa, média e alta.
- Categorizar metas: Estudos, Trabalho, Saúde, Pessoal, Finanças e Geral.
- Pesquisar metas pelo título em tempo real.
- Filtrar por situação, prioridade, categoria e favoritas.
- Ordenar por data de criação, prazo, prioridade e pontuação.

### 3.3. Acompanhamento

- Definição de prazos para metas.
- Identificação visual de metas atrasadas.
- Progresso individual em percentual.
- Criação e gerenciamento de subtarefas.
- Atualização automática do progresso conforme as subtarefas são concluídas.
- Conclusão automática da meta quando todas as subtarefas forem finalizadas, conforme a implementação realizada.
- Registro do timestamp de conclusão.

### 3.4. Integridade da pontuação

As operações relacionadas à pontuação foram organizadas com transações Room (`withTransaction`), buscando garantir consistência entre o estado das metas e o saldo do estudante.

- Concluir uma meta adiciona seus pontos.
- Desconcluir uma meta retira os pontos correspondentes.
- Excluir logicamente uma meta concluída deduz temporariamente seus pontos.
- Restaurar uma meta recupera os pontos correspondentes, sem contabilização duplicada.
- As operações relacionadas à conclusão, exclusão, restauração e edição da pontuação são tratadas considerando a integridade dos dados.

## 4. Migração do banco de dados Room

A versão do banco de dados foi atualizada de 1 para 2, com a implementação da migração segura `MIGRATION_1_2`.

### 4.1. Código da migração

```kotlin
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE meta ADD COLUMN favorita INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE meta ADD COLUMN prioridade TEXT NOT NULL DEFAULT 'MEDIA'")
        db.execSQL("ALTER TABLE meta ADD COLUMN categoria TEXT NOT NULL DEFAULT 'Geral'")
        db.execSQL("ALTER TABLE meta ADD COLUMN prazo INTEGER DEFAULT NULL")
        db.execSQL("ALTER TABLE meta ADD COLUMN dataCriacao INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE meta ADD COLUMN dataConclusao INTEGER DEFAULT NULL")
        db.execSQL("ALTER TABLE meta ADD COLUMN arquivada INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE meta ADD COLUMN excluida INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE meta ADD COLUMN dataExclusao INTEGER DEFAULT NULL")

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `subtarefa` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `metaId` INTEGER NOT NULL,
                `titulo` TEXT NOT NULL,
                `concluida` INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY(`metaId`) REFERENCES `meta`(`id`) ON DELETE CASCADE
            )
        """.trimIndent())

        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_subtarefa_metaId` ON `subtarefa` (`metaId`)"
        )
    }
}
```

### 4.2. Preservação dos dados

A migração utiliza comandos `ALTER TABLE` e `CREATE TABLE`, preservando os registros existentes e atribuindo valores padrão aos novos campos.

Não foi utilizado `fallbackToDestructiveMigration`.

## 5. Compilação e testes

### 5.1. Compilação

- **Tarefa executada:** `app:assembleDebug`.
- **Resultado informado:** compilação concluída com sucesso (`Build finished successfully`).

### 5.2. Testes unitários

Foi criado o arquivo `MetaModuleTest.kt`, contemplando verificações de:

- Cálculo do percentual de progresso das subtarefas.
- Identificação de metas atrasadas.
- Ordenação por prioridade.
- Ordenação por pontuação.
- Lógica de duplicação de metas.

**Resultado informado:** testes unitários criados e validados.

## 6. Resultado final

O módulo de metas foi ampliado com recursos de recuperação, organização, personalização, acompanhamento e gerenciamento avançado.

As funcionalidades foram integradas à arquitetura existente, preservando o uso de Room para persistência local e Jetpack Compose para interface.

O resultado amplia as possibilidades de gerenciamento de metas no Avança Jovem, oferecendo maior controle sobre tarefas, prazos, prioridades, recompensas e progresso individual.

## 7. Observação sobre validação

Este relatório documenta os resultados apresentados pela ferramenta de desenvolvimento. A confirmação definitiva do funcionamento de todos os fluxos depende da execução dos testes funcionais no aplicativo, incluindo migração do banco, restauração de metas e consistência da pontuação em diferentes cenários.

---

**Projeto:** Avança Jovem  
**Módulo:** Metas  
**Data do relatório:** 30 de novembro de 2026
