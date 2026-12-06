# Diagnóstico e planejamento - configuração inicial do Firebase

## Objetivo

Preparar o projeto Android **Avança Jovem** para uma integração futura controlada do Firebase, sem iniciar login, armazenamento no Firestore ou sincronização com Room nesta etapa.

## Diagnóstico completo

### Projeto Android

- **Nome:** Avança Jovem
- **Application ID:** `br.edu.ifpe.avancajovem`
- **Módulo Android:** `:app`
- **Localização do código:** `src/app/src/main/java/br/edu/ifpe/avancajovem`
- **SDK mínimo:** API 24
- **SDK de compilação:** 36
- **SDK alvo:** 36
- **Versão Java:** 11
- **Offline:** o MVP usa Room como armazenamento principal

### Tecnologias identificadas

- Kotlin 2.1.10
- Jetpack Compose
- Material 3
- Navigation Compose 2.8.8
- Room 2.8.5 com KSP
- Coroutines 1.10.1
- Flow e StateFlow
- Lifecycle Runtime KTX 2.10.0
- Retrofit 2.11.0 e Gson Converter
- Android Gradle Plugin 9.1.1
- Gradle Wrapper 9.4.1
- JUnit e testes instrumentados básicos

### Arquitetura atual

O projeto segue uma arquitetura em camadas simples:

```text
MainActivity
  -> AppDatabase
  -> AvancaJovemRepository
  -> ViewModels
  -> Jetpack Compose
  -> AppNavHost
```

- `MainActivity.kt` cria o banco Room e o repositório.
- `AppNavHost.kt` configura Home, criação e detalhe de metas, histórico e recompensas.
- Os ViewModels são associados às telas por factories locais.
- Os estados da interface usam `StateFlow`, `UiState` e `Flow`.
- A persistência real é local, feita por Room e DAOs.
- Existe um `AvancaJovemApiService` baseado em Retrofit, mas ele é apenas um placeholder e não participa do fluxo atual.

## Entidades Room

### EstudanteEntity

- Tabela: `estudante`
- `id: Long`, chave primária fixa em `1L`
- `nome: String`
- `pontos: Int`

### MetaEntity

- Tabela: `meta`
- `id: Long`, chave primária gerada pelo Room
- `titulo: String`
- `descricao: String`
- `pontos: Int`
- `concluida: Boolean`
- `recompensa: String`

### RecompensaEntity

- Tabela: `recompensa`
- `id: Long`, chave primária gerada pelo Room
- `nome: String`
- `descricao: String`
- `pontosNecessarios: Int`

### ConclusaoEntity

- Tabela: `conclusao`
- `id: Long`, chave primária gerada pelo Room
- `metaId: Long`, chave estrangeira para `meta.id`
- `dataConclusao: Long`
- `pontosRecebidos: Int`
- Exclusão em cascata da meta apaga suas conclusões.
- `metaId` possui índice único, impedindo mais de uma conclusão ativa por meta.
- `dataConclusao` possui índice para consultas ordenadas do histórico.

Não há relação persistida diretamente com uma coleção ou usuário do Firebase. Isso deverá permanecer separado até uma funcionalidade futura ser definida e aprovada.

## Armazenamento local atual

O banco chama `avancajovem_database` e possui `version = 1`.

O `AppDatabase` inicia dados padrão no primeiro uso:

- estudante com ID `1` e nome `Estudante`;
- cinco recompensas iniciais;
- duas metas iniciais opcionais.

O `AvancaJovemRepository` concentra:

- criação e edição de metas;
- alternância da conclusão;
- concessão e remoção de pontos;
- exclusão de metas;
- registro de conclusão no histórico;
- recuperação de estudantes, metas, recompensas e histórico por `Flow`.

As operações principais usam `try/catch`, `Result`, transações Room e mensagens amigáveis nos ViewModels. O padrão não deve ser substituído por chamadas Firebase nesta configuração inicial.

## Configuração Gradle atual

### Arquivo de projeto `src/build.gradle.kts`

Atualmente declara o plugin Google Services com versão `4.6.0`:

```kotlin
id("com.google.gms.google-services") version "4.6.0" apply false
```

### Arquivo do módulo `src/app/build.gradle.kts`

Já contém no estado atual:

- o alias do plugin Android;
- o plugin Kotlin Compose;
- o plugin KSP;
- uma aplicação redundante de `com.android.application`;
- o plugin `com.google.gms.google-services`;
- Firebase BoM `35.2.0`;
- Firebase Analytics.

Observação: `com.android.application` já é aplicado por `alias(libs.plugins.android.application)`. A aplicação adicional deve ser removida após confirmação de que não havia outra finalidade.

O arquivo `google-services.json` existe em `src/app/google-services.json` e indica o application ID `br.edu.ifpe.avancajovem`. Ele está listado no `.gitignore`, mas a configuração pode ter sido criada anteriormente sem estar rastreada pelo Git.

## Diagnóstico da configuração Firebase atual

Existe uma configuração inicial parcial:

- Google Services Plugin declarado no projeto e no módulo;
- Firebase Android BoM declarado;
- Firebase Analytics declarado;
- arquivo `google-services.json` presente localmente;
- plugin associado ao application ID correto.

Ainda não há no projeto:

- dependência `firebase-auth`;
- dependência `firebase-firestore`;
- código de inicialização Firebase;
- telas ou chamadas de autenticação;
- modelos ou repositórios Firestore;
- sincronização de Room com Firebase.

O Firebase é inicializado automaticamente pelo SDK Android e pelo Google Services Plugin em instalações que possuem `google-services.json` válido. Não é necessário criar uma inicialização manual para apenas reconhecer as bibliotecas.

## Documentação oficial consultada

- Configuração Android do Firebase: https://firebase.google.com/docs/android/setup
- Firebase Authentication para Android: https://firebase.google.com/docs/auth/android/start
- Cloud Firestore para Android: https://firebase.google.com/docs/firestore/quickstart

As recomendações oficiais usam o Firebase Android BoM para manter versões compatíveis. Para esta base, a linha atual `firebase-bom:35.2.0` é compatível com dependências sem versão individual no módulo.

## Dependências planejadas

Adicionar ao módulo `src/app`:

```kotlin
implementation("com.google.firebase:firebase-auth")
implementation("com.google.firebase:firebase-firestore")
```

O BoM já existente deverá continuar controlando suas versões:

```kotlin
implementation(platform("com.google.firebase:firebase-bom:35.2.0"))
```

Firebase Analytics pode permanecer apenas se o projeto tiver confirmado essa necessidade. Ele não é obrigatório para Authentication ou Firestore.

Não adicionar dependências duplicadas, Google Sign-In ou bibliotecas de login nesta parte. O Google Sign-In não faz parte do escopo.

## Configuração necessária no Firebase Console

### Já presumida como existente

- projeto Firebase `avanca-98a50`;
- aplicativo Android registrado com package `br.edu.ifpe.avancajovem`;
- arquivo `google-services.json` correspondente ao aplicativo;
- configuração `project_id` e `mobilesdk_app_id` compatíveis.

Essas informações devem ser confirmadas manualmente no Firebase Console antes da implementação. Não devem ser consideradas válidas sem essa confirmação.

### Configurações futuras necessárias

1. Habilitar **Authentication** apenas quando o recurso for aprovado.
2. Habilitar um provedor de Authentication explicitamente aprovado. Esta parte não inclui Google.
3. Criar o banco **Cloud Firestore** apenas quando o armazenamento remoto for implementado.
4. Revisar e publicar **Security Rules** antes de qualquer leitura ou escrita pelo app.

### SHA-1

SHA-1 não é necessário apenas para registrar o app ou usar dependências de Auth/Firestore em esta fase. Ele deverá ser solicitado somente por provedores que exigirem credenciais OAuth, como o Google Sign-In, explicitamente fora do escopo atual.

## Arquivos que poderão ser modificados na implementação aprovada

Após aprovação da próxima etapa:

- `src/app/build.gradle.kts`;
- `src/build.gradle.kts`, se o plugin precisar ser normalizado;
- `src/app/google-services.json`, substituído ou confirmado manualmente;
- `src/app/src/main/AndroidManifest.xml`, apenas se uma permissão ou configuração necessária aparecer;
- `src/app/src/test/...` ou testes instrumentados, para validação da configuração;
- `ai/outputs/implementacao_parte_1.md`, para registrar a implementação concluída.

Não modificar nesta fase:

- entidades Room;
- DAOs;
- repositório Room;
- ViewModels;
- telas Compose;
- navegação;
- regras de conclusão e pontos;
- arquivos fora do módulo Android.

## Riscos técnicos

1. **Configuração não correspondente:** `google-services.json` pode pertencer a outro projeto ou package, causando falha no processamento do plugin.
2. **Arquivo ignorado:** o arquivo pode existir somente na máquina atual e não estar disponível em outros clones.
3. **Versões incompatíveis:** o projeto usa AGP 9.1.1 e Gradle 9.4.1; Firebase e o plugin devem ser testados antes de novas alterações.
4. **Configuração de análise sem necessidade:** Analytics não faz parte das quatro funcionalidades do MVP.
5. **Leitura ou escrita remota sem regras:** não ativar Firestore no app sem Security Rules adequadas.
6. **Mistura de responsabilidades:** sincronizar Room e Firebase cedo demais pode duplicar dados e alterar o MVP offline.
7. **Plugins duplicados:** a declaração de `com.android.application` no módulo é redundante.
8. **Credenciais expostas:** `google-services.json` contém identificadores públicos, mas não deve ser compartilhado por cópia inadequada de configuração. Chaves privadas ou credenciais de console não devem entrar no código.
9. **Falha no Google Services:** o build pode falhar se o JSON estiver ausente ou o package não corresponder.

## Ordem recomendada da implementação

1. Confirmar que o projeto Firebase possui o aplicativo Android com application ID correto.
2. Confirmar a origem e o conteúdo de `src/app/google-services.json`.
3. Limitar o plugin ao uso necessário e remover a declaração redundante de `com.android.application`.
4. Manter o Firebase Android BoM atual e, após avaliação, adicionar `firebase-auth` e `firebase-firestore` sem versões individuais.
5. Manter a configuração do Google Services no nível do módulo.
6. Validar a resolução das dependências com o Gradle do projeto.
7. Executar `assembleDebug`.
8. Corrigir apenas erros introduzidos pela configuração.
9. Registrar pendências externas e o resultado em `implementacao_parte_1.md`.

## Configurações externas pendentes

- confirmar acesso ao projeto Firebase `avanca-98a50`;
- confirmar o app Android registrado;
- baixar ou substituir `google-services.json` se o arquivo local não corresponder ao console;
- decidir se Authentication será habilitado em etapa futura;
- decidir se Cloud Firestore será criado em etapa futura;
- não configurar SHA-1 nesta fase, porque Google Sign-In está fora do escopo;
- não habilitar login, regras ou armazenamento remoto sem novas aprovações.

## Critério para aprovação

O planejamento está pronto para implementação após a equipe confirmar:

1. que o projeto Firebase atual é o projeto oficial;
2. que o application ID está correto;
3. que o arquivo `google-services.json` pertence ao projeto oficial;
4. que esta etapa deve adicionar apenas dependências e reconhecimento do Firebase;
5. que Room continuará sendo a única persistência funcional desta fase.

Nenhuma implementação foi realizada além das configurações que já existiam no estado atual do repositório antes deste diagnóstico.
