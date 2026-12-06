# Planejamento: Integração do Firestore, Migração e Sincronização (Parte 3) — Android Avança Jovem

## 1. Diagnóstico da Persistência Atual
O aplicativo utiliza atualmente o **Room Database** como única fonte de verdade para persistência local. Os dados são armazenados localmente no dispositivo do usuário através de entidades Room, DAOs e Repositórios dedicados, gerenciados via ViewModels e corrotinas do Kotlin. 
- **Limitação atual:** Os dados ficam restritos ao dispositivo local. Caso o usuário desinstale o app, limpe os dados ou troque de aparelho, as informações são perdidas ou inacessíveis.
- **Objetivo:** Introduzir o **Firebase Cloud Firestore** como camada de sincronização remota e backup na nuvem, mantendo o Room intacto para garantir alta performance, suporte a consultas complexas e funcionamento totalmente offline.

## 2. Levantamento das Entidades e Dados a Sincronizar
Com base na análise do projeto atual, identificamos as seguintes entidades principais que necessitam de persistência e sincronização:
1. **Usuário / Perfil** (dados cadastrais associados à autenticação).
2. **Módulos / Trlhas de Aprendizado / Progresso** (conforme o escopo do app Avança Jovem).
3. **Atividades / Tarefas / Anotações do Usuário** (registros criados localmente pelo aluno/jovem).

*(Nota: Mantemos estritamente as entidades já existentes no Room, sem inventar novos modelos ou relacionamentos fora do escopo).*

## 3. Estrutura Proposta do Firestore e Organização por UID
Para garantir o isolamento completo dos dados entre contas e evitar qualquer mistura de informações, a árvore de coleções do Firestore será estruturada hierarquicamente utilizando o **UID** fornecido pelo Firebase Authentication como raiz dos dados do usuário:

```text
/users/{uid} (Documento de perfil do usuário)
  ├── /progresso/{progressoId} (Coleção de registros de progresso)
  ├── /atividades/{atividadeId} (Coleção de registros criados pelo usuário)
  └── /configuracoes/{configId} (Preferências locais sincronizadas)