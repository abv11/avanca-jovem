# Parte 4 — Planejamento de Segurança, Testes e Validação Final

## 1. Diagnóstico da Segurança

A integração do aplicativo **Avança Jovem** com o Firebase Authentication (Google Sign-In) e Cloud Firestore exige a proteção rigorosa dos dados pessoais dos estudantes (metas, progresso, pontuações e histórico).

### Diagnóstico Atual:
1. **Isolamento de Dados no Room (Local):**
   - O banco de dados Room armazena `ownerUid` em todas as tabelas com suporte a partição local (`estudante`, `meta`, `conclusao`).
   - Dados legados usam a constante `__LEGACY__`. Ao autenticar com o Firebase, os dados são migrados para o `ownerUid` correspondente.

2. **Necessidade de Regras no Cloud Firestore:**
   - O Firestore não pode aceitar regras permissivas (`allow read, write: if true;`).
   - Deve ser garantido que um usuário autenticado com UID `X` só consiga ler, criar, atualizar ou excluir documentos pertencentes ao UID `X`.
   - O catálogo de recompensas (`recompensas`) deve ser de leitura pública para usuários autenticados, mas gravação restrita.

---

## 2. Regras Necessárias do Firestore (`firestore.rules`)

As regras declarativas do Firestore garantem a segurança no nível da nuvem independente da interface:

```rules
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {

    function isAuthenticated() {
      return request.auth != null;
    }

    function isOwner(userId) {
      return isAuthenticated() && request.auth.uid == userId;
    }

    function isDocOwner() {
      return isAuthenticated() && request.resource.data.ownerUid == request.auth.uid;
    }

    function isExistingDocOwner() {
      return isAuthenticated() && resource.data.ownerUid == request.auth.uid;
    }

    // Subcoleções hierárquicas por usuário: /users/{userId}/...
    match /users/{userId} {
      allow read, write: if isOwner(userId);

      match /metas/{metaId} {
        allow read, write: if isOwner(userId);
      }

      match /conclusoes/{conclusaoId} {
        allow read, write: if isOwner(userId);
      }
    }

    // Coleção de estudantes por UID
    match /estudantes/{userId} {
      allow read, write: if isOwner(userId);
    }

    // Coleções no nível raiz filtradas por ownerUid
    match /metas/{metaId} {
      allow read: if isExistingDocOwner();
      allow create: if isDocOwner()
        && request.resource.data.titulo is string
        && request.resource.data.titulo.size() > 0
        && request.resource.data.pontos is int
        && request.resource.data.pontos > 0;
      allow update: if isExistingDocOwner() && isDocOwner();
      allow delete: if isExistingDocOwner();
    }

    match /conclusoes/{conclusaoId} {
      allow read: if isExistingDocOwner();
      allow create: if isDocOwner()
        && request.resource.data.metaId is int
        && request.resource.data.pontosRecebidos is int;
      allow update: if isExistingDocOwner() && isDocOwner();
      allow delete: if isExistingDocOwner();
    }

    // Catálogo global de recompensas
    match /recompensas/{recompensaId} {
      allow read: if isAuthenticated();
      allow write: if false;
    }
  }
}
```

---

## 3. Proteção por UID

- **Identificador Principal:** O UID atribuído pelo Firebase Auth é a única chave de partição usada no app. O e-mail não é utilizado como chave primária de segurança.
- **Transição Local/Nuvem:** O `AvancaJovemRepository` mantêm o estado reativo `activeOwnerUid`. Ao logar, o repositório atualiza o `activeOwnerUid`, alternando automaticamente as consultas Room (`getAllMetasFlow(ownerUid)`) para isolar a visualização dos dados.

---

## 4. Permissões de Acesso

- **Leitura (Read):** Permitida exclusivamente para documentos onde `request.auth.uid == userId` ou `resource.data.ownerUid == request.auth.uid`.
- **Criação (Create):** Exige que o novo documento traga `ownerUid == request.auth.uid` e valida tipos/restrições de campos (ex: pontos > 0, título não vazio).
- **Atualização (Update):** Exige que tanto o documento existente quanto a modificação pertençam ao usuário autenticado.
- **Exclusão (Delete):** Permitida somente se o documento pertencer ao UID autenticado.

---

## 5. Proteção das Sessões e Troca de Conta

- **Logout / Troca de Usuário:** Ao efetuar logout, o `activeOwnerUid` reverte para `__LEGACY__` ou limpa os seletores em memória. O app cancela corrotinas e observadores ativos para evitar vazamento de dados de sessão anterior na tela.
- **Recuperação de Sessão:** Na inicialização, a existência de token válido do `FirebaseAuth.getInstance().currentUser` reativa automaticamente o `activeOwnerUid` correspondente.

---

## 6. Plano de Testes

1. **Testes de Autenticação:**
   - Login com conta Google (validação de token e obtenção de UID).
   - Cancelamento do fluxo de login (preservação do estado offline local).
   - Logout e troca de conta (verificação do isolamento dos dados).
2. **Testes do Firestore & Regras:**
   - Tentativa de leitura/gravação sem autenticação (deve falhar com `PERMISSION_DENIED`).
   - Tentativa de acesso a documentos de outro UID (deve falhar com `PERMISSION_DENIED`).
   - Gravação de dados próprios (deve suceder).
3. **Testes de Sincronização e Funcionamento Offline:**
   - Operações em modo offline (salvamento imediato no Room local).
   - Reconexão e sincronização bidirecional.
   - Prevenção de duplicidades durante re-tentativas.

---

## 7. Critérios de Aprovação

- Nenhuma regra irrestrita (`allow read, write: if true;`) no Firestore.
- Compilação limpa do projeto sem quebrar nenhuma funcionalidade existente (Metas, Recompensas, Histórico, Lixeira, Arquivadas).
- Testes unitários do projeto executando e passando.
- Isolamento garantido entre usuários locais e remotos.

---

## 8. Riscos Técnicos

- **Diferenças de Schema:** Garantido via migrações Room `MIGRATION_1_2` e `MIGRATION_2_3` com `fallbackToDestructiveMigration()` para segurança do ambiente de desenvolvimento.
- **Falha de Rede durante Sincronização:** Mitigado pelo design *Room-first*, onde o banco Room garante funcionamento e armazenamento imediato no dispositivo.

---

## 9. Arquivos Envolvidos

- `firestore.rules` (Novas regras de segurança)
- `src/app/src/main/java/br/edu/ifpe/avancajovem/data/repository/AvancaJovemRepository.kt`
- `src/app/src/main/java/br/edu/ifpe/avancajovem/data/local/AppDatabase.kt`
- `src/app/src/main/java/br/edu/ifpe/avancajovem/data/local/entity/MetaEntity.kt`
- `src/app/src/main/java/br/edu/ifpe/avancajovem/data/local/dao/MetaDao.kt`
