# PARTE 1 — DIAGNÓSTICO DO PROJETO E CONFIGURAÇÃO INICIAL DO FIREBASE

## INSTRUÇÕES

Analise detalhadamente o projeto Android Avança Jovem, desenvolvido com Kotlin e Jetpack Compose, examinando sua estrutura real, arquitetura, arquivos existentes e funcionalidades.

Identifique as tecnologias utilizadas, incluindo Kotlin, Jetpack Compose, Material 3, Room, Coroutines, Flow, bibliotecas, dependências e configurações Gradle.

Examine a organização dos pacotes e identifique as principais classes, entidades, DAOs, repositórios, ViewModels, telas e componentes de navegação.

Verifique como o aplicativo realiza atualmente o armazenamento, a recuperação, a edição e a exclusão dos dados.

Identifique todas as entidades existentes e seus respectivos campos, relacionamentos e identificadores.

Analise os arquivos de configuração do projeto Android e identifique os requisitos necessários para integrar o Firebase.

Consulte a documentação oficial do Firebase para verificar as configurações e dependências recomendadas.

Elabore um planejamento específico para preparar o aplicativo para utilizar:

- Firebase Authentication.
- Cloud Firestore.
- Google Services Plugin.

Explique a finalidade das configurações necessárias e onde deverão ser realizadas.

Após elaborar o planejamento, aguarde a aprovação antes de iniciar qualquer implementação.

### IMPLEMENTAÇÃO

Após a aprovação do planejamento, realizar diretamente pela IDE:

1. Configurar o plugin Google Services.
2. Adicionar as dependências necessárias do Firebase.
3. Configurar as dependências do Firebase Authentication e Cloud Firestore.
4. Verificar a compatibilidade das versões utilizadas.
5. Preparar a configuração do arquivo google-services.json.
6. Verificar a inicialização do Firebase no aplicativo.
7. Realizar os ajustes necessários nos arquivos Gradle.
8. Validar se o projeto reconhece corretamente as bibliotecas Firebase.

Caso seja necessário criar o projeto no Firebase Console, registrar o aplicativo Android, configurar SHA-1 ou obter o google-services.json, explicar os procedimentos necessários ao usuário.

Não inventar credenciais ou configurações externas.

### VALIDAÇÃO

Após implementar as configurações:

- Verificar a resolução das dependências.
- Verificar o reconhecimento do Google Services.
- Verificar a configuração do Firebase.
- Executar o build do projeto quando possível.
- Identificar e corrigir erros relacionados às alterações realizadas.

Registrar qualquer configuração externa que ainda esteja pendente.

## RESTRIÇÕES

- Não implementar o login com Google.
- Não criar telas de autenticação.
- Não implementar o armazenamento no Firestore.
- Não implementar sincronização de dados.
- Não modificar entidades, DAOs ou repositórios sem necessidade.
- Não substituir o Room.
- Não alterar a arquitetura existente sem justificativa.
- Não inventar arquivos, classes ou dependências.
- Não adicionar dependências duplicadas.
- Não utilizar versões incompatíveis.
- Não inventar credenciais Firebase.
- Não modificar funcionalidades fora do escopo.
- Não executar commits automaticamente.
- Não afirmar que uma configuração foi concluída sem verificá-la.
- Não iniciar a implementação antes da aprovação do planejamento.

## SAÍDAS

### 1. Planejamento

Criar:

`/ai/outputs/parte_1_diagnostico_configuracao.md`

O documento deverá apresentar:

- Diagnóstico completo do projeto.
- Arquitetura e tecnologias identificadas.
- Estrutura de pastas e arquivos relevantes.
- Levantamento das entidades e dos dados existentes.
- Diagnóstico do armazenamento local.
- Análise das configurações Gradle.
- Dependências necessárias.
- Requisitos para integração Firebase.
- Configurações necessárias no Firebase Console.
- Arquivos que precisarão ser modificados.
- Riscos técnicos.
- Ordem recomendada da implementação.

### 2. Registro da implementação

Após a aprovação e conclusão da implementação, criar:

`/ai/outputs/implementacao_parte_1.md`

O documento deverá apresentar:

- Configurações realizadas.
- Dependências adicionadas.
- Arquivos criados ou modificados.
- Explicação das alterações.
- Testes executados.
- Resultado do build.
- Problemas encontrados.
- Pendências externas.
- Recomendações técnicas.

Ao finalizar, apresentar um resumo das alterações realizadas e os arquivos modificados.