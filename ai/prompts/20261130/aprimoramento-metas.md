# APRIMORAMENTO COMPLETO DO MÓDULO DE METAS — AVANÇA JOVEM

Analise o projeto atual e aprimore o módulo de metas, implementando funcionalidades úteis de gerenciamento, organização, recuperação e acompanhamento.

Utilize a arquitetura, os componentes, as entidades, os ViewModels, os repositórios e o Room já existentes. Não reconstrua funcionalidades que já estão implementadas.

## 1. Gerenciamento e segurança
- Implementar opção de desfazer exclusão de uma meta.
- Criar uma lixeira de metas excluídas recentemente.
- Permitir restaurar metas excluídas.
- Permitir exclusão permanente com confirmação.
- Permitir duplicar uma meta, criando um novo registro independente.
- Permitir arquivar e desarquivar metas.

## 2. Organização
- Permitir favoritar metas.
- Adicionar níveis de prioridade: baixa, média e alta.
- Permitir categorizar metas.
- Implementar pesquisa por título.
- Adicionar filtros por situação, categoria e prioridade.
- Permitir ordenar por data de criação, prazo, prioridade e pontuação.

## 3. Acompanhamento
- Permitir definir prazo para uma meta.
- Identificar visualmente metas atrasadas.
- Permitir acompanhar o progresso individual em percentual.
- Permitir criar subtarefas para dividir metas maiores em etapas menores.
- Registrar a data de conclusão da meta.
- Atualizar automaticamente o progresso conforme as subtarefas forem concluídas, quando aplicável.

## 4. Pontuação e integridade dos dados
- Preservar o sistema atual de pontos e recompensas.
- Garantir que concluir, desconcluir, editar, excluir, restaurar e arquivar metas não provoque duplicações ou inconsistências na pontuação.
- Ao excluir uma meta concluída, tratar corretamente os pontos correspondentes.
- Ao restaurar uma meta, preservar seu estado e evitar contabilizar pontos novamente.
- Garantir operações consistentes e seguras, preferencialmente utilizando transações Room quando necessário.

## 5. Interface
- Integrar as funcionalidades ao design atual do Avança Jovem.
- Manter a identidade visual e os padrões existentes do Jetpack Compose.
- Criar uma interface organizada, intuitiva e sem excesso de informações.
- Preservar as seções de metas em andamento e metas concluídas.
- Disponibilizar acesso à lixeira e às metas arquivadas sem poluir a tela principal.
- Implementar estados vazios e mensagens de confirmação adequados.

## 6. Requisitos técnicos
- Analisar primeiro a estrutura atual para evitar duplicações.
- Reutilizar os componentes existentes sempre que possível.
- Atualizar as entidades de domínio, entidades Room, DAOs, repositórios, ViewModels e telas somente quando necessário.
- Se houver alterações no banco, implementar migrações Room seguras, preservando os dados existentes.
- Não utilizar fallbackToDestructiveMigration para contornar migrações.
- Preservar compatibilidade com os registros já cadastrados.
- Não modificar funcionalidades externas ao módulo de metas sem necessidade.
- Evitar dependências adicionais desnecessárias.

## 7. Testes e entrega
Verificar:
- Criação, edição e duplicação.
- Conclusão e desconclusão.
- Exclusão, desfazer exclusão e restauração.
- Exclusão permanente.
- Arquivamento e desarquivamento.
- Pesquisa, filtros e ordenação.
- Prazos, progresso e subtarefas.
- Integridade da pontuação em todos os cenários.
- Persistência após reiniciar o aplicativo.
- Migração do banco de dados.

Executar os testes disponíveis, corrigir erros e verificar a compilação do projeto.

Ao finalizar, apresentar um relatório com arquivos modificados, funcionalidades implementadas, migrações realizadas, testes executados e eventuais pendências.

**IMPORTANTE:** implemente diretamente no projeto existente. Priorize estabilidade, preservação dos dados e integração com a arquitetura atual. Não faça reformulações desnecessárias e não altere configurações do Firebase, Gradle ou build assinado. Não considere uma funcionalidade concluída sem verificar seu funcionamento.
