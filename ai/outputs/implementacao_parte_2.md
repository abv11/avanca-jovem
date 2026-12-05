# Registro da implementação - autenticação Google

## Estado da implementação

A implementação do fluxo de autenticação com conta Google foi aplicada no projeto.

As funcionalidades dependentes de configuração externa ainda não podem ser validadas em dispositivo até que Firebase Authentication, OAuth e SHA sejam configurados no console oficial.

Nenhum código utiliza e-mail como identificador principal. O `FirebaseUser.uid` é usado como `ownerUid` no Room.

## Funcionalidades implementadas

- estado inicial de autenticação com usuário carregando;
- tela de login Compose com Google;
- integração visual com cores, tipografia, cartões, espaçamento e componentes do tema existente;
- login com Credential Manager e Google ID;
- troca do ID token Google por credencial Firebase;
- autenticação com `FirebaseAuth.signInWithCredential`;
- identificação do usuário por `FirebaseUser.uid`;
- aplicação do UID ao repositório Room;
- recuperação da sessão pelo `FirebaseAuth.currentUser`;
- logout;
- troca de conta Google;
- tela de perfil com nome, e-mail e foto;
- separação visual entre dados da conta Google e dados locais do app;
- navegação protegida para telas principais após autenticação;
- tela de perfil integrada à navegação;
- diálogo para decisão de importação dos dados legados;
- integração com os métodos de migração já existentes no repositório;
- encerramento da sessão não exclui dados locais.

## Arquivos criados

- `src/app/src/main/java/br/edu/ifpe/avancajovem/data/auth/AuthRepository.kt`
- `src/app/src/main/java/br/edu/ifpe/avancajovem/ui/features/auth/AuthViewModel.kt`
- `src/app/src/main/java/br/edu/ifpe/avancajovem/ui/features/auth/LoginScreen.kt`
- `src/app/src/main/java/br/edu/ifpe/avancajovem/ui/features/auth/ProfileScreen.kt`

## Arquivos modificados

- `src/app/build.gradle.kts`
- `src/gradle/libs.versions.toml`
- `src/app/src/main/java/br/edu/ifpe/avancajovem/MainActivity.kt`
- `src/app/src/main/java/br/edu/ifpe/avancajovem/ui/navigation/AppNavHost.kt`
- `src/app/src/main/java/br/edu/ifpe/avancajovem/ui/navigation/NavTarget.kt`
- `src/app/src/main/java/br/edu/ifpe/avancajovem/ui/features/home/HomeScreen.kt`

## Classes e métodos principais

### `AuthRepository`

Responsável por:

- observar `FirebaseAuth`;
- recuperar o usuário atual;
- iniciar login Google com Credential Manager;
- trocar o ID token Google por uma credencial Firebase;
- obter o UID;
- atualizar o proprietário ativo no Room;
- verificar migração legada;
- executar logout.

Os cancelamentos são convertidos em `SignInCancelledException` e não exibem falha técnica na tela.

### `AuthViewModel`

Encapsula o estado Compose e expõe:

- estado de autenticação;
- estado de carregamento do login;
- mensagens de erro amigáveis;
- ações de login, logout e migração.

### `LoginScreen`

Tela Compose de entrada que utiliza os componentes e as cores do tema `AvancaJovemTheme`.

### `ProfileScreen`

Tela Compose que mostra:

- nome da conta Google;
- e-mail da conta;
- foto da conta;
- ação para trocar de conta;
- ação de logout.

O e-mail é usado somente para apresentação no perfil.

### `AuthenticatedAppNavHost`

Mantém o grafo principal disponível somente após autenticação e inclui o destino `profile`.

Ao trocar ou encerrar a conta, o estado de autenticação direciona a interface novamente para login.

## Dependências utilizadas

- Firebase BoM `33.7.0`;
- `firebase-auth`;
- `firebase-analytics`;
- `firebase-firestore`, mantido sem uso nesta implementação;
- `androidx.credentials:credentials:1.3.0`;
- `androidx.credentials:credentials-play-services-auth:1.3.0`;
- `com.google.android.libraries.identity.googleid:googleid:1.1.1`;
- `io.coil-kt:coil-compose:2.7.0`.

Nenhuma nova dependência foi utilizada para armazenar tokens ou dados remotos.

## Integração com Room

Após sucesso ou recuperação da sessão:

1. `FirebaseUser.uid` é obtido;
2. `AvancaJovemRepository.setActiveOwnerUid(uid)` é chamado;
3. os fluxos de estudante, metas, conclusões e histórico passam a usar o UID ativo;
4. dados de outra conta não são apresentados automaticamente.

Os dados legados continuam separados por `LEGACY_OWNER_UID`. O usuário pode importar ou recusar a migração no primeiro login.

## Testes executados

Foi executado:

- `./gradlew assembleDebug`;
- `./gradlew :app:compileDebugKotlin`.

O comando `assembleDebug` chegou à resolução e compilação do projeto, mas ficou bloqueado em uma etapa prolongada de `mergeExtDexDebug` e foi encerrado pelo ambiente.

O comando separado `compileDebugKotlin` chegou a executar o compilador Kotlin e revelou erros existentes em partes do projeto fora da implementação atual de autenticação.

Nenhum teste de login real foi executado sem dispositivo/emulador autenticável e sem configuração externa.

## Problemas encontrados

### Ambiente

O ambiente não possuía `JAVA_HOME` configurado nem SDK Android definido.

Foram resolvidos:

- instalação do JDK Temurin 17;
- instalação do Android SDK Platform 36;
- uso explícito de `JAVA_HOME`, `ANDROID_HOME` e `ANDROID_SDK_ROOT`.

### Compilação Kotlin

Não foram encontrados erros relacionados aos novos arquivos de autenticação ou ao `AppNavHost` após a correção estrutural da navegação.

Os erros restantes pertencem a interfaces existentes do projeto que não estão alinhadas com o repositório atual:

- `MetasArquivadasFlow` e `MetasLixeiraFlow` são referenciados por ViewModels sem existir no repositório atual;
- `MetaWithSubtarefas.toDomain()` recebe argumentos incompatíveis;
- métodos como `softDeleteMeta`, `restaurarMeta`, `arquivarMeta`, `duplicarMeta`, `toggleFavorita`, `adicionarSubtarefa` e `deleteSubtarefa` não estão disponíveis nas assinaturas do repositório atual;
- `CriarMetaViewModel` e `DetalheMetaViewModel` chamam parâmetros que não existem nas assinaturas atuais.

Esses erros são anteriores ou fora do escopo desta implementação e não foram alterados.

## Resultados dos casos solicitados

Não foram validados no dispositivo:

- login bem-sucedido;
- cancelamento;
- falha de autenticação;
- persistência da sessão;
- logout;
- troca de conta;
- recuperação da sessão;
- navegação após autenticação.

Isso ocorre porque requerem configuração externa do Firebase, SHA-1, OAuth, provedor Google habilitado e um dispositivo/emulador compatível.

## Pendências externas

- habilitar Google como provedor no Firebase Authentication;
- confirmar o SHA-1 de desenvolvimento no Firebase Console;
- confirmar o SHA-1 de distribuição;
- confirmar o OAuth 2.0 do tipo Web application;
- substituir `google-services.json` por uma versão oficial atualizada, se necessário;
- confirmar o projeto Firebase e o application ID;
- testar manualmente os cenários de login e troca de conta;
- corrigir separadamente os erros existentes de ViewModels e repositório identificados pela compilação Kotlin.
