# Planejamento da autenticação Google no Avança Jovem

## Objetivo e limite desta etapa

Definir o planejamento completo para autenticar usuários do aplicativo com uma conta Google por meio do Firebase Authentication, sem iniciar a implementação nesta fase.

Esta etapa não inclui:

- sincronização com Firestore;
- alteração das entidades para remover ou substituir o Room;
- armazenamento de senhas ou tokens;
- uso do e-mail como identificador principal;
- exclusão de dados locais;
- alteração de funcionalidades fora do fluxo de autenticação e perfil;
- commits automáticos.

O Firebase Authentication deverá ser usado para identidade e sessão, enquanto o Room continuará sendo a persistência principal do MVP.

## Diagnóstico da autenticação atual

### Autenticação e sessão

Não existe tela de login, gerenciamento de sessão ou logout no estado atual.

O aplicativo começa diretamente na rota `home`. A `FirebaseAuth` não é observada pela navegação e não há `AuthStateListener` ou `FirebaseUser` utilizado pelas telas.

### Estrutura de navegação

A navegação atual está concentrada em `AppNavHost.kt`, com `NavHost` iniciado em `NavTarget.Home.route`.

Os destinos principais são:

- `home`;
- `criar_meta`;
- `detalhe_meta/{metaId}`;
- `historico`;
- `recompensas`;
- `lixeira`;
- `arquivadas`.

Não há destino de autenticação nem uma tela de perfil. A barra inferior é exibida apenas nas três telas principais.

### Arquitetura atual

O fluxo existente é:

```text
MainActivity
  -> AppDatabase
  -> AvancaJovemRepository
  -> ViewModels
  -> Jetpack Compose
  -> AppNavHost
```

`MainActivity.kt` cria o banco e o repositório e entrega o repositório diretamente à navegação.

### Persistência por usuário

O projeto já possui isolamento local por usuário em metas, conclusões e estudante por meio de `ownerUid`.

`AvancaJovemRepository.setActiveOwnerUid(...)` altera o proprietário ativo e faz os fluxos Room mudarem para os dados correspondentes. Isso deve ser utilizado como ponto central da integração.

`LEGACY_OWNER_UID` representa os dados locais antigos. O repositório já contém os métodos:

- `getLegacyMigrationStatus(ownerUid)`;
- `importarDadosLegados(ownerUid)`;
- `naoImportarDadosLegados(ownerUid)`.

Esses métodos permitem decidir sobre a importação dos dados locais legados após o primeiro login. Eles não devem ser removidos nem substituir a persistência existente.

### Dependências e configuração

O módulo já declara:

- Firebase BoM `33.7.0`;
- `firebase-auth`;
- `firebase-analytics`;
- `firebase-firestore`;

Apesar de já existir `firebase-auth`, não há código de autenticação utilizando essa biblioteca.

O módulo aplica o plugin Google Services e possui `src/app/google-services.json`. O JSON identifica o package `br.edu.ifpe.avancajovem` e contém um cliente OAuth do tipo 3.

O arquivo não deve ser tratado como confirmação de que Login com Google está habilitado no Firebase Console. Configurações externas ainda precisam ser verificadas.

## Fluxo de login planejado

### Identidade visual da tela de login

A nova tela de login deverá seguir a identidade visual e os padrões de interface já utilizados no Avança Jovem.

O layout deverá reutilizar, de forma consistente:

- as cores principais e secundárias definidas no tema Compose existente;
- a tipografia Material 3 já aplicada nas telas do aplicativo;
- os formatos de botões, cartões, espaçamentos, margens e arredondamentos utilizados nas interfaces atuais;
- os componentes visuais e estados de carregamento já adotados pelo projeto;
- o comportamento responsivo e o suporte a edge-to-edge existentes.

A tela deverá integrar-se naturalmente à experiência visual do aplicativo, sem parecer uma interface independente ou com outro estilo. O botão de entrada com Google deverá ser composto e estilizado dentro da linguagem visual do Avança Jovem, sem substituir o tema do aplicativo por uma aparência genérica.

Antes da implementação visual, deverão ser reutilizados os tokens e temas já definidos em `ui/theme`, como cores, tipografia e MaterialTheme, além dos padrões dos componentes existentes. Novos estilos só deverão ser criados quando forem estritamente necessários para estados específicos da autenticação.

1. O `MainActivity` cria o banco, o repositório e o ViewModel de sessão ou navegação.
2. A aplicação observa `FirebaseAuth.authStateListener` ou `FirebaseAuth.currentUser`.
3. Se houver usuário autenticado no SDK:
   - recuperar o `FirebaseUser`;
   - obter `uid`;
   - chamar `AvancaJovemRepository.setActiveOwnerUid(uid)`;
   - iniciar ou manter a navegação principal.
4. Se não houver usuário autenticado:
   - iniciar em uma nova tela de login;
   - não liberar as telas de metas, histórico, recompensas ou perfil.
5. Na tela de login, o usuário toca em “Entrar com Google”.
6. O app solicita uma credencial Google com Credential Manager.
7. A credencial selecionada fornece o ID token Google.
8. O app troca o ID token por uma credencial Firebase com `GoogleAuthProvider.getCredential(...)`.
9. O app chama `FirebaseAuth.signInWithCredential(...)`.
10. Após sucesso:
    - obter o `FirebaseUser`;
    - obter o UID;
    - atualizar o proprietário ativo no Room;
    - obter nome, e-mail e URL da foto para o perfil;
    - navegar para a tela principal.

O cancelamento pelo usuário não deve ser apresentado como falha técnica. A interface deve continuar na tela de login e informar apenas que a seleção foi cancelada.

## Integração com Firebase Authentication

O padrão recomendado é usar o SDK oficial com Credential Manager, conforme a documentação atual do Firebase para Android.

O ViewModel ou repositório de autenticação deverá encapsular:

- observação do usuário atual;
- abertura da seleção Google;
- troca do ID token por credencial Firebase;
- atualização do estado de autenticação;
- logout;
- troca de conta;
- tratamento de erros.

A tela Compose não deve acessar diretamente o SDK do Firebase nem manipular a persistência Room.

O estado de login deverá expor pelo menos:

- carregando;
- não autenticado;
- autenticado;
- erro amigável;
- dados básicos do perfil.

O UID do Firebase será a única chave de identidade usada pelo aplicativo. E-mail não será chave nem usado para selecionar dados.

## Configurações necessárias

Antes da implementação, confirmar e executar manualmente os itens externos:

1. O projeto Firebase oficial é `avanca-98a50`.
2. O aplicativo Android está registrado com `br.edu.ifpe.avancajovem`.
3. Google está habilitado como provedor em Firebase Authentication.
4. A impressão digital SHA-1 da variante de desenvolvimento foi registrada no Firebase Console.
5. Uma impressão digital SHA-1 será registrada para a publicação ou distribuição relevante.
6. Existe um OAuth 2.0 Client ID do tipo “Web application” fornecido ao app como `default_web_client_id`.
7. O `google-services.json` é atualizado após o provedor e os clientes OAuth serem configurados.

O projeto já contém um cliente OAuth de tipo 3 no JSON atual, mas o planejamento não afirma que ele corresponde ao requisito externo sem a confirmação no console.

Não inventar SHA, chaves OAuth ou valores de cliente. Essas informações devem vir da configuração oficial do projeto.

## Dependências previstas

Adicionar ou confirmar no módulo `src/app`:

- `firebase-auth`, já presente;
- `androidx.credentials:credentials`;
- `androidx.credentials:credentials-play-services-auth`;
- `com.google.android.libraries.identity.googleid:googleid`.

A versão das bibliotecas Firebase deve continuar controlada pelo BoM. As versões das bibliotecas Credential Manager e Google ID devem ser compatíveis com o AGP, Kotlin e Compose atuais.

A dependência de imagens ficará restrita à integração de foto do perfil. Por segurança e previsibilidade, pode-se usar uma biblioteca Compose já consolidada, como Coil, somente se o projeto não tiver outra solução compatível. Não será necessário armazenar a foto localmente.

O `firebase-firestore` não deverá ser usado nesta etapa, mesmo que já esteja declarado no Gradle.

## Identificação por UID

O UID obtido por `FirebaseUser.uid` será enviado ao repositório por `setActiveOwnerUid(uid)`.

Todos os fluxos locais existentes usarão esse UID:

- estudante;
- metas;
- conclusões;
- histórico;
- pontos;
- migração legada.

Ao trocar de conta, o proprietário ativo será substituído pelo UID da nova conta antes de qualquer dado ser coletado pela interface.

Os ViewModels observam os fluxos do repositório, mas não armazenam os dados em estado global fora do fluxo ativo. A troca deve provocar emissão nova dos dados da conta correspondente.

## Persistência da sessão

A sessão não deverá ser persistida manualmente em SharedPreferences com senha ou token.

O Firebase SDK mantém e restaura a sessão interna do usuário. Na inicialização:

1. o ViewModel espera pelo estado inicial de autenticação;
2. `FirebaseAuth.currentUser` é consultado;
3. quando `currentUser` não é nulo, o UID é aplicado ao repositório;
4. a navegação principal é aberta;
5. quando é nulo, a tela de login é aberta.

Um `AuthStateListener` pode manter a navegação sincronizada com login, logout e invalidação da sessão.

## Logout

Planejamento do logout:

1. limpar o proprietário ativo no repositório ou substituí-lo por `LEGACY_OWNER_UID`;
2. chamar `FirebaseAuth.signOut()`;
3. limpar a pilha de navegação;
4. iniciar o fluxo em `login`;
5. não excluir metas, histórico, pontos ou conclusões locais.

Isso garante que dados locais continuam disponíveis no dispositivo para migração ou uso futuro, mas não são mostrados após o logout.

## Troca de conta

A troca de conta deverá:

1. iniciar explicitamente a seleção Google;
2. solicitar que o usuário selecione uma conta no Credential Manager;
3. obter o novo UID;
4. detectar diferença entre UID atual e novo UID;
5. trocar `activeOwnerUid` antes de atualizar qualquer tela;
6. verificar a migração legada para o novo UID;
7. não copiar dados da conta anterior.

Não se deve reutilizar o e-mail para diferenciar contas. Se o mesmo e-mail estiver associado a outro UID Firebase, o UID continuará sendo a identidade usada.

Para permitir a troca mesmo quando já existe uma sessão, o login pode ser realizado separadamente em vez de depender apenas da lista de contas previamente autorizadas.

## Recuperação da sessão

Na abertura do aplicativo:

- o Firebase SDK é inicializado pelo Google Services Plugin e `google-services.json`;
- a sessão persistida pelo SDK pode ser restaurada;
- o app fica em estado de carregamento até `currentUser` ser determinado;
- o UID recuperado define novamente os dados Room exibidos;
- falha na validação da sessão devolve o usuário ao login.

## Migração dos dados legados

Após o primeiro login bem-sucedido:

1. consultar `getLegacyMigrationStatus(uid)`;
2. enquanto não houver decisão registrada, consultar o usuário se deseja importar os dados legados;
3. em caso positivo, chamar `importarDadosLegados(uid)`;
4. em caso negativo, chamar `naoImportarDadosLegados(uid)`;
5. registrar a decisão para não perguntar novamente.

O método de importação já ignora metas padrão não modificadas e copia apenas dados relevantes para o novo UID.

A migração deve ocorrer uma vez por UID. Alternar contas não importa automaticamente dados de outra conta.

## Integração com o perfil

O perfil deve ser integrado em uma tela Compose nova, acessível por um ponto claro da interface atual.

Os dados da conta Google exibidos deverão ser separados dos dados do aplicativo:

- dados Google:
  - nome de exibição;
  - e-mail;
  - foto;
- dados do app:
  - pontos;
  - metas;
  - conclusões;
  - histórico;
  - progresso;
  - recompensas.

O e-mail pode ser exibido no perfil, mas não usado como identificador.

Os dados próprios do app continuarão vindo do Room por `ownerUid`. Eles não serão escritos no perfil nem misturados ao objeto `FirebaseUser`.

Ao trocar a conta, o perfil deve substituir imediatamente nome, e-mail e foto. Os dados locais seguintes deverão ser somente do novo UID.

## Integração com navegação

Adicionar ao `NavTarget` um destino como `login` e, possivelmente, `perfil`.

O `NavHost` deve possuir uma condição de autenticação antes dos destinos protegidos.

As duas formas aceitáveis são:

1. dois grafos separados: login e aplicação autenticada;
2. um destino inicial temporário de carregamento que direciona para login ou home.

A primeira opção é mais simples de proteger contra navegação direta entre telas, pois o aplicativo só cria o grafo principal após autenticação.

Ao fazer logout ou trocar de conta:

- limpar o back stack;
- navegar para o login;
- evitar restaurar destinos existentes associados à conta anterior.

## Tratamento de erros

Os erros precisam ser convertidos em mensagens amigáveis na interface.

Casos previstos:

- usuário cancela a seleção: continuar no login sem erro técnico;
- sem Internet: “Não foi possível entrar. Verifique sua conexão e tente novamente.”;
- credencial Google inválida: “Não foi possível autenticar sua conta Google.”;
- falha no Firebase: “Não foi possível entrar agora. Tente novamente.”;
- SHA ou configuração OAuth incorretos: mostrar diagnóstico técnico no log e mensagem amigável na tela;
- usuário excluído ou sessão invalidada: voltar ao login;
- falha ao trocar o UID ou carregar Room: não fechar o app e mostrar mensagem adequada;
- falha ao salvar progresso Room: usar exatamente: “Não foi possível salvar seu progresso. Tente novamente.”

No código, toda operação Room usada para troca ou migração deverá permanecer protegida por `try/catch`. Os erros não devem ser registrados com token, ID token ou credenciais completas.

O app não deve armazenar:

- senha Google;
- ID token;
- access token;
- credenciais OAuth;
- dados privados em logs.

## Arquivos que precisarão ser modificados

Após aprovação da implementação, os candidatos principais são:

- `src/app/build.gradle.kts`;
- `src/gradle/libs.versions.toml`;
- `src/app/src/main/java/br/edu/ifpe/avancajovem/MainActivity.kt`;
- `src/app/src/main/java/br/edu/ifpe/avancajovem/ui/navigation/AppNavHost.kt`;
- `src/app/src/main/java/br/edu/ifpe/avancajovem/ui/navigation/NavTarget.kt`;
- `src/app/src/main/res/values/strings.xml`;
- `src/app/google-services.json`, substituído apenas por uma versão oficial atualizada.

Arquivos novos previstos:

- tela de login Compose;
- ViewModel de autenticação;
- repositório ou gerenciador de autenticação;
- tela de perfil;
- componentes de perfil ou menu de conta;
- testes unitários e/ou instrumentados do fluxo.

Arquivos existentes que não precisam mudar funcionalmente, salvo integração necessária:

- entidades Room;
- DAOs;
- `AvancaJovemRepository.kt`, exceto adaptações mínimas já previstas para o estado ativo;
- telas de metas, histórico e recompensas;
- componentes de metas e pontos.

## Riscos técnicos

1. **SHA-1 ausente ou incorreto:** login falha em desenvolvimento ou publicação.
2. **OAuth client incorreto:** uso de Android client em vez do Web client server ID pode causar erro de configuração.
3. **Google não habilitado no Firebase:** `signInWithCredential` falha.
4. **google-services.json desatualizado:** as credenciais OAuth não ficam disponíveis no build.
5. **Arquivo JSON incompatível ou ausente:** o Google Services Plugin não consegue configurar o app.
6. **Sessão restaurada com usuário inválido:** é necessário validar o estado e voltar ao login.
7. **Troca de UID sem limpeza da navegação:** dados da conta anterior podem aparecer momentaneamente.
8. **Migração legada mal definida:** dados podem ser copiados duas vezes ou para conta errada.
9. **Mix entre identidade Google e dados locais:** o e-mail não pode virar chave.
10. **Room ainda ativo para UID legado:** usuário novo pode receber dados inexistentes ou padrão indevido.
11. **Falha na troca da imagem do perfil:** não deve afetar login nem dados locais.
12. **Versões incompatíveis de Credential Manager:** exigir validação contra a versão atual do AGP e das dependências.
13. **Session listener disparando durante troca:** o fluxo precisa evitar navegações intermediárias incorretas.
14. **Operações Room fora de transação:** pode deixar migração, pontos ou perfil em estado incoerente.

## Estratégia de validação após implementação

Os testes deverão registrar resultados reais. Casos mínimos:

- login bem-sucedido;
- cancelamento da seleção Google;
- falha de rede;
- falha de autenticação Firebase;
- recuperação da sessão após fechar e abrir o app;
- logout;
- troca entre duas contas;
- ausência de dados da conta anterior;
- navegação protegida após login;
- retorno ao login após sessão inválida;
- migração legada aceita;
- migração legada recusada;
- erro amigável em operação Room.

Sempre que possível, separar testes unitários dos testes instrumentados. Testes reais de conta Google dependem de configuração externa, SHA válido e dispositivo/emulador compatível.

## Documentação oficial consultada

- Firebase: Login com Google no Android:
  https://firebase.google.com/docs/auth/android/google-signin
- Firebase: Gerenciamento de usuários:
  https://firebase.google.com/docs/auth/android/manage-users
- Firebase: Configuração Android:
  https://firebase.google.com/docs/android/setup
- Android Credential Manager:
  https://developer.android.com/identity/credential-manager
- Android Sign-in with Google:
  https://developer.android.com/identity/sign-in/credential-manager-siwg

## Critério para aprovação

O planejamento estará pronto para implementação somente após aprovação explícita da equipe, incluindo:

1. confirmação de que a integração pode modificar navegação e telas;
2. confirmação da configuração oficial do Firebase;
3. habilitação externa do provedor Google;
4. confirmação dos SHA-1;
5. confirmação da migração dos dados legados;
6. confirmação de que Firestore continuará fora desta etapa;
7. confirmação de que nome, e-mail e foto podem ser exibidos no perfil.

Nenhuma implementação de autenticação foi iniciada nesta etapa.