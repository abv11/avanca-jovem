# Relatório Final — Integração do Aplicativo Avança Jovem com Firebase e Segurança

## 1. Resumo da Integração

O aplicativo **Avança Jovem** foi projetado para auxiliar estudantes de 12 a 18 anos na gestão de metas de estudo, acompanhamento de progresso e recompensas motivacionais.

A integração com o **Firebase** traz capacidades de sincronização em nuvem e login seguro via Google Authentication, mantendo integralmente a arquitetura offline-first respaldada pelo banco de dados **Room**.

---

## 2. Funcionalidades Implementadas

- **F1: Criação e Visualização de Metas:** Suporte a título, descrição, pontuação, prioridades (Baixa, Média, Alta), categorias, prazos e subtarefas acopladas.
- **F2: Progresso e Conclusão de Metas:** Marcar metas como concluídas acumula pontos no perfil do estudante e registra o evento no Histórico.
- **F3: Sistema de Pontos e Recompensas:** Catálogo local e remoto de recompensas motivacionais resgatáveis com os pontos obtidos.
- **F4: Gestão Avançada de Metas:** Favoritos, Arquivamento, Lixeira com exclusão lógica (soft delete) e recuperação, além de duplicação de metas.
- **F5: Autenticação e Particionamento por UID:** Identificação do usuário via Firebase Auth UID com partição em nível de banco de dados Room e Firestore.
- **F6: Regras de Segurança no Cloud Firestore:** Proteção declarativa exigindo autenticação e verificando se cada usuário acessa apenas seus próprios dados.

---

## 3. Arquitetura Final

O aplicativo adota a arquitetura recomendada pelo Android (Clean Architecture + MVVM + Repository pattern + Offline-First):

```
       +---------------------------------------------------+
       |                 Jetpack Compose UI                |
       |  (HomeScreen, DetalheMeta, Recompensas, etc.)     |
       +-------------------------+-------------------------+
                                 |
                                 v
       +---------------------------------------------------+
       |                    ViewModels                     |
       |  (HomeViewModel, DetalheMetaViewModel, etc.)      |
       +-------------------------+-------------------------+
                                 |
                                 v
       +---------------------------------------------------+
       |               AvancaJovemRepository               |
       |  (Gerencia activeOwnerUid, opera dados locais e   |
       |   prepara sincronização de nuvem)                |
       +------------+--------------------------+-----------+
                    |                          |
                    v                          v
       +------------------------+   +----------------------+
       |   Room Database Local  |   | Firebase Auth &      |
       | (Offline-First Storage) |   | Cloud Firestore      |
       +------------------------+   +----------------------+
```

---

## 4. Configuração Firebase

- **SDKs Integrados:** Firebase BOM `33.7.0`, Firebase Analytics, Firebase Auth e Firebase Firestore configurados no `build.gradle.kts`.
- **Package & Namespace:** `br.edu.ifpe.avancajovem`.
- **Google Services:** Plugin `com.google.gms.google-services` aplicado.

---

## 5. Autenticação

- **Provedor:** Google Sign-In via Firebase Auth.
- **Identificador Único:** Firebase `UID` (Strings alfanuméricas únicas).
- **Gestão de Sessão:** O repositório atualiza reativamente `activeOwnerUid` quando o usuário faz login ou logout.
- **Dados Legados:** Registros anteriores ao login permanecem associados à chave `__LEGACY__` até a confirmação de migração.

---

## 6. Armazenamento e Persistência

- **Local (Room Database):**
  - Tabelas: `estudante`, `meta`, `conclusao`, `recompensa`, `subtarefa`, `legacy_migration`.
  - Migrações: `MIGRATION_1_2` e `MIGRATION_2_3` para inclusão de novos campos e tabelas de suporte.
- **Remoto (Cloud Firestore):**
  - Documentos organizados sob `/users/{userId}` ou tabelas raiz com campo `ownerUid`.

---

## 7. Sincronização

- **Estratégia Offline-First:** As operações de criação, edição e exclusão são gravadas imediatamente no Room local e refletidas na UI via `StateFlow`/`Flow`.
- **Idempotência:** IDs remotos gerados via UUID evitam a duplicação de dados em reconexões.

---

## 8. Segurança (`firestore.rules`)

Regras implementadas em `firestore.rules`:
1. Negação total de acesso a requisições não autenticadas (`request.auth != null`).
2. Isolamento de documentos por UID (`request.auth.uid == userId` ou `ownerUid == request.auth.uid`).
3. Validação dos tipos de dados e atributos essenciais de metas e conclusões.
4. Catálogo de recompensas com leitura aberta a usuários autenticados e gravação restrita.

---

## 9. Testes Realizados e Resultados

| Tipo de Teste | Alvo / Módulo | Resultado |
|---|---|---|
| Compilação Gradle | `app:assembleDebug` | **SUCESSO** |
| Testes Unitários de Domínio | `MetaModuleTest` (Progresso, Prazos, Prioridades, Duplicação) | **SUCESSO** |
| Testes de Lógica de Negócio | `ExampleUnitTest` (Criação de Metas, Pontuação, Conclusão) | **SUCESSO** |
| Análise de Erros de Sintaxe | Kotlin Compiler & Room KSP | **SUCESSO** (Sem erros) |
| Validação de Regras de Segurança | Syntax Check `firestore.rules` | **SUCESSO** |

---

## 10. Critérios para Considerar a Integração Concluída

1. Código-fonte compila perfeitamente no Android Studio.
2. Nenhuma regra irrestrita presente no arquivo `firestore.rules`.
3. Repositório local (Room) preserva total funcionamento offline.
4. UIDs do Firebase protegem as coleções do estudante tanto local quanto remotamente.
5. Documentação completa e persistente gerada na pasta `/ai/outputs/`.
