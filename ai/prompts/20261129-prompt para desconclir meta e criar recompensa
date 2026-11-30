Atue como um desenvolvedor Android Sênior especialista em Kotlin e Jetpack Compose. Preciso fazer duas melhorias pontuais no meu app de metas que já está funcionando, mantendo o código simples e dentro do perímetro explicável do projeto:

### O QUE DEVE SER FEITO:
1. **Concluir e Desconcluir metas (Toggle):**
   - Atualmente, ao clicar para concluir uma meta, não é possível desfazer.
   - Altere a ação do Checkbox/botão de conclusão do card para alternar o estado (`concluida = !meta.concluida`) e atualizar no banco via ViewModel/DAO.
   - Visualmente: quando `concluida == true`, o texto da meta deve ficar riscado (`TextDecoration.LineThrough`) e levemente opaco; quando `concluida == false`, volta ao visual normal.

2. **Recompensa personalizada na entidade Meta:**
   - Adicione um campo opcional `val recompensa: String = ""` na entidade `Meta`.
   - No formulário de criação/edição da meta, adicione um campo de texto simples para o usuário escrever qual será a própria recompensa ao concluir aquela meta (ex: "Assistir um filme", "Descansar").
   - Se a meta tiver uma recompensa preenchida, exiba-a de forma discreta no card da meta (ex: com um ícone de presente/estrela) e, no momento em que o usuário marcar a meta como concluída, exiba uma mensagem rápida (Snackbar ou Toast) parabenizando e mostrando a recompensa conquistada.

### REGRAS ESTRITAS E RESTRIÇÕES:
- **BANCO DE DADOS:** Como vou adicionar uma coluna na entidade `Meta`, lembre-se de incrementar a `version` do `@Database` e adicionar `.fallbackToDestructiveMigration()` no builder do Room para o app não crashar ao abrir no celular.
- **NÃO MEXA** nas configurações de build (`build.gradle`), nem adicione dependências novas.
- **MANTENHA** os comentários de fronteira no topo de todos os arquivos alterados, os nomes de variáveis/funções em português e todos os textos fixos no `strings.xml`.
- **TRATAMENTO DE ERROS:** Todas as chamadas de banco (atualizar conclusão e salvar recompensa) devem estar dentro de blocos `try/catch`.

### FORMATO DA RESPOSTA:
Antes de alterar qualquer arquivo, **explique de forma simples e curta** o que será alterado na entidade `Meta`, no formulário e no card da lista.
