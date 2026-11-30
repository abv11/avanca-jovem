# PROMPT — FINALIZAÇÃO DO APLICATIVO, SWIPE PARA EDITAR/EXCLUIR E PREPARAÇÃO PARA RELEASE

Atue como um desenvolvedor Android Sênior, especialista em Kotlin, Jetpack Compose, Material 3, arquitetura Android e publicação de aplicativos.

Estou desenvolvendo um aplicativo de gerenciamento de metas para o projeto final da disciplina de Desenvolvimento para Dispositivos Móveis, do IFPE.

**CONTEXTO FUNDAMENTAL:**

Meu aplicativo já está implementado, compila e funciona corretamente. A listagem de metas, o armazenamento dos dados, a navegação e as funcionalidades existentes estão funcionando.

Portanto, não quero uma reformulação, reconstrução ou melhoria geral do projeto.

Quero realizar uma intervenção extremamente pontual, segura e controlada, preservando integralmente tudo o que já funciona.

O objetivo é implementar o gesto de deslizar nos cards das metas e preparar o aplicativo para a geração do APK assinado e o teste de instalação exigido pelo manual do projeto.

---

## 1. FUNCIONALIDADE PRINCIPAL: SWIPE PARA EDITAR E EXCLUIR METAS

Na tela principal, onde são exibidos os cards das metas cadastradas, implemente os seguintes comportamentos:

### 1.1. Deslizar para a esquerda — EDITAR

Quando o usuário deslizar um card para a esquerda:

- Identifique exclusivamente a meta correspondente àquele card.
- Acione a funcionalidade de edição já existente no projeto.
- Abra o formulário ou diálogo de edição, conforme a arquitetura atual do aplicativo.
- Preencha os campos com os dados atuais da meta selecionada.
- Permita que o usuário altere os dados e salve as modificações.
- Utilize o mecanismo de atualização já existente no ViewModel, DAO ou camada responsável.

**Comportamento visual:**

- Apresente um fundo visual que indique edição.
- Utilize uma cor adequada à identidade visual atual do aplicativo.
- Exiba um ícone de lápis ou equivalente.
- Não exclua, duplique ou remova o card da lista.
- Após o acionamento da edição, o card deve retornar à posição original.

### 1.2. Deslizar para a direita — EXCLUIR

Quando o usuário deslizar um card para a direita:

- Identifique exclusivamente a meta correspondente àquele card.
- Acione a função de exclusão já existente no projeto.
- Remova somente a meta selecionada.
- Atualize a listagem conforme o mecanismo de atualização de dados já utilizado pelo aplicativo.

**Comportamento visual:**

- Apresente um fundo visual de alerta.
- Utilize a cor de erro já disponível no tema do aplicativo.
- Exiba um ícone de lixeira ou equivalente.

**Segurança da exclusão:**

- Antes de implementar qualquer confirmação, verifique se já existe um mecanismo de confirmação de exclusão.
- Se existir, reutilize-o.
- Se não existir, não acrescente uma nova tela ou fluxo complexo. Preserve a simplicidade e a experiência atual do aplicativo.
- Proteja a operação com try/catch.
- Não permita que uma falha na exclusão provoque o fechamento inesperado do aplicativo.

### 1.3. Requisitos técnicos do gesto

- Utilize SwipeToDismissBox do Material 3, caso esteja disponível na versão já utilizada pelo projeto.
- Caso a versão atual não disponibilize esse componente, utilize uma alternativa compatível com as dependências existentes.
- Não atualize versões de bibliotecas.
- Não adicione dependências.
- Não altere a arquitetura do aplicativo.
- Não implemente funcionalidades duplicadas.
- Respeite os estados e callbacks já existentes.
- Evite problemas de identificação dos itens durante a atualização da lista.
- Garanta que o gesto funcione individualmente em cada card.

---

## 2. PRESERVAÇÃO ABSOLUTA DO PROJETO

ESTA É A REGRA MAIS IMPORTANTE DE TODA A IMPLEMENTAÇÃO.

O aplicativo já funciona corretamente. Sua responsabilidade é acrescentar a funcionalidade solicitada sem comprometer o funcionamento anterior.

### Arquivos e estruturas que NÃO DEVEM SER ALTERADOS:

- Entities.
- DAOs.
- Database.
- Configurações do Room.
- build.gradle e build.gradle.kts.
- settings.gradle e settings.gradle.kts.
- AndroidManifest.xml.
- Color.kt.
- Theme.kt.
- strings.xml.
- Sistema de navegação.
- Estrutura de pacotes.
- ViewModels, salvo se uma integração estritamente necessária e comprovadamente inexistente exigir uma alteração mínima.
- Estados de Carregamento, Vazio, Erro e Sucesso.
- Funcionalidades de cadastro.
- Funcionalidades de listagem.
- Funcionalidades de atualização.
- Funcionalidades de persistência.
- Qualquer outra funcionalidade já implementada.

Não altere nenhum desses arquivos por conveniência, preferência pessoal ou tentativa de refatoração.

Se alguma alteração nesses arquivos for indispensável, interrompa a implementação e explique a necessidade antes de realizá-la.

### Restrições adicionais:

1. Não refatore códigos que não estejam diretamente relacionados ao Swipe.
2. Não renomeie classes, funções, variáveis ou arquivos existentes.
3. Não apague comentários.
4. Não remova comentários de fronteira.
5. Não altere a identidade visual.
6. Não substitua componentes existentes sem necessidade.
7. Não crie telas adicionais.
8. Não modifique o comportamento dos botões existentes.
9. Não altere a lógica de persistência.
10. Não introduza dependências externas.

Mantenha o padrão de nomenclatura em português já adotado no projeto.

---

## 3. TRATAMENTO DE ERROS E ESTABILIDADE

Todas as operações relacionadas à edição e à exclusão devem respeitar o tratamento de erros já existente.

- Preserve os blocos try/catch.
- Não esconda exceções silenciosamente.
- Não provoque fechamento inesperado do aplicativo.
- Não deixe a interface em um estado inconsistente.
- Preserve a atualização da interface após operações bem-sucedidas.
- Em caso de falha, utilize o mecanismo de comunicação de erros já existente.

Não crie um novo sistema de tratamento de erros.

---

## 4. VERIFICAÇÃO TÉCNICA ANTES DE FINALIZAR

Depois de implementar o Swipe, verifique:

1. Se o projeto continua compilando.
2. Se a tela principal continua abrindo normalmente.
3. Se as metas continuam sendo listadas.
4. Se o gesto para a esquerda abre a edição da meta correta.
5. Se os dados aparecem preenchidos corretamente no formulário.
6. Se a edição salva as alterações.
7. Se o gesto para a direita exclui somente a meta selecionada.
8. Se os demais cards permanecem funcionando.
9. Se os dados continuam persistidos após fechar e abrir o aplicativo.
10. Se os quatro estados da tela continuam funcionando.

Execute as verificações de compilação disponíveis no projeto, sem alterar configurações de build.

Não declare que um teste em dispositivo físico foi realizado se você não o executou.

---

## 5. PREPARAÇÃO PARA O BUILD ASSINADO — ETAPA 4 DO MANUAL

Após a implementação, verifique se o projeto está tecnicamente preparado para gerar uma versão release.

Entretanto, atenção:

**NÃO CONFIGURE A ASSINATURA POR CÓDIGO.**

A geração do APK assinado deverá ser realizada manualmente pelo Android Studio.

Você deve apenas verificar e informar:

- Se existe algum problema que impeça a geração do APK release.
- Se o projeto apresenta configurações de versão adequadas.
- Se o applicationId já está definido.
- Se versionCode e versionName já estão configurados.
- Se o arquivo .gitignore contém as regras *.jks e *.keystore.
- Se existe algum risco de inclusão acidental da keystore no Git.
- Se existem configurações incompatíveis com a geração do APK release.

Não modifique essas configurações.

Não crie arquivos de assinatura.

Não solicite senhas.

Não escreva senhas em arquivos.

Não armazene credenciais no código.

Não crie uma keystore automaticamente.

Não altere o build.gradle para configurar assinatura.

Se encontrar alguma pendência, apresente-a separadamente para que eu possa resolvê-la manualmente.

---

## 6. PREPARAÇÃO PARA O TESTE DE INSTALAÇÃO — ETAPA 3 DO MEU PLANEJAMENTO

O manual exige que o APK seja instalado no celular de uma pessoa de outro grupo, sem explicações prévias sobre o funcionamento do aplicativo.

Prepare uma lista objetiva de verificação para esse teste.

Inclua:

- Instalação e abertura do aplicativo.
- Identificação da finalidade do aplicativo.
- Compreensão da listagem de metas.
- Facilidade para cadastrar uma meta.
- Facilidade para editar uma meta usando o gesto para a esquerda.
- Facilidade para excluir uma meta usando o gesto para a direita.
- Compreensão dos ícones e indicações visuais.
- Verificação de possíveis dificuldades de navegação.
- Observação de travamentos ou comportamentos inesperados.

Não invente resultados.

Prepare também um modelo para preenchimento posterior em docs/teste-instalacao.md, respeitando o formato de documentação já existente, caso o arquivo já esteja criado.

Não registre o teste como concluído antes de ele acontecer efetivamente.

---

## 7. DOCUMENTAÇÃO E REGISTRO DE USO DE IA

Verifique se existe o arquivo docs/USO_DE_IA.md.

Se existir, não apague nem substitua os registros anteriores.

Prepare uma nova linha referente à implementação do Swipe, contendo:

- Data.
- Responsável.
- Recurso utilizado: Gemini Agent Mode.
- O que foi solicitado.
- O que foi feito com a resposta.

Não invente que aceitei ou adaptei alterações que ainda não revisei.

Se necessário, apresente a linha sugerida separadamente para que eu registre o resultado real depois de revisar o código.

Preserve os comentários de fronteira existentes.

---

## 8. FORMATO OBRIGATÓRIO DE TRABALHO

Não comece alterando arquivos imediatamente.

Siga rigorosamente esta sequência:

### FASE 1 — ANÁLISE

Examine a estrutura atual do projeto.

Identifique:

- O arquivo responsável pela tela principal.
- O componente responsável pelos cards das metas.
- Como funciona atualmente a edição.
- Como funciona atualmente a exclusão.
- Como a lista é atualizada.
- Quais componentes do Material 3 já estão disponíveis.
- Quais arquivos realmente precisam ser modificados.

### FASE 2 — PLANO DE IMPLEMENTAÇÃO

Antes de escrever qualquer código, apresente:

1. Os arquivos que pretende alterar.
2. O motivo de cada alteração.
3. Como o gesto para a esquerda será implementado.
4. Como o gesto para a direita será implementado.
5. Como serão preservados os comportamentos existentes.
6. Quais arquivos permanecerão intocados.
7. Quais verificações serão realizadas.

Aguarde minha autorização antes de modificar os arquivos.

### FASE 3 — IMPLEMENTAÇÃO CONTROLADA

Depois da minha autorização:

- Modifique somente os arquivos aprovados.
- Faça a menor alteração possível.
- Preserve integralmente os códigos não relacionados à funcionalidade.
- Não aceite refatorações desnecessárias.
- Não modifique arquivos adicionais sem autorização.

### FASE 4 — REVISÃO E COMPILAÇÃO

Apresente:

- Resumo das alterações.
- Arquivos efetivamente modificados.
- Funcionalidades preservadas.
- Resultado da compilação.
- Resultado das verificações executadas.
- Pendências para a geração manual do APK assinado.

### FASE 5 — INSTRUÇÕES MANUAIS

Ao finalizar, forneça um passo a passo objetivo para:

1. Abrir Build no Android Studio.
2. Selecionar Generate Signed App Bundle / APK.
3. Selecionar APK.
4. Criar ou selecionar a keystore compartilhada do grupo.
5. Guardar a keystore e as senhas em local seguro, fora do repositório.
6. Preencher os dados de assinatura no assistente do Android Studio.
7. Selecionar a variante release.
8. Gerar o APK.
9. Localizar o arquivo app-release.apk.
10. Instalar o APK em outro celular.
11. Executar o teste de corredor.
12. Registrar os resultados em docs/teste-instalacao.md.

Não execute nem simule essas etapas manuais.

---

## 9. CRITÉRIO FINAL DE ACEITAÇÃO

A implementação só poderá ser considerada concluída quando:

- O aplicativo continuar compilando.
- O aplicativo continuar abrindo normalmente.
- Todas as funcionalidades anteriores permanecerem intactas.
- Deslizar para a esquerda permitir editar a meta selecionada.
- Deslizar para a direita permitir excluir a meta selecionada.
- A edição preservar os dados existentes e salvar as alterações.
- A exclusão atingir somente a meta selecionada.
- A persistência continuar funcionando.
- Os quatro estados da tela permanecerem preservados.
- Nenhuma dependência nova tiver sido adicionada.
- Nenhuma configuração de assinatura tiver sido modificada.
- Nenhuma senha ou keystore tiver sido inserida no código.
- A documentação existente tiver sido preservada.

**REGRA DE OURO:**

Não transforme uma implementação pontual em uma reconstrução do aplicativo.

Não tente melhorar aquilo que não foi solicitado.

Não altere aquilo que já funciona.

Priorize estabilidade, compatibilidade, simplicidade e preservação do projeto.

Quero uma implementação de qualidade profissional, mas compatível com o nível de complexidade do aplicativo e com o que estudantes do Ensino Médio Integrado em Informática conseguem compreender e explicar.

Comece exclusivamente pela FASE 1 — ANÁLISE. Não escreva nem altere código antes de apresentar o plano e receber minha autorização.
