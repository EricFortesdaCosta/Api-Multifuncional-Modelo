# API Mercato - Release 1.5

Esta versao introduz melhorias no fluxo de projetos, permitindo que o app trabalhe com multiplas salas por projeto e expondo metadados que facilitam o rastreio da criacao.

## Principais mudancas

- **Salas dinamicas**: `salas[]` substitui o campo antigo `nomeDaSala`. Cada entrada contem `nomeDaSala` e a lista `itens` daquela sala. Para compatibilidade, o backend ainda aceita/retorna `nomeDaSala`, mas os apps devem migrar para `salas`.
- **Metadados exibidos**: `GET /v1/projects` agora retorna `createdAt` (Instant em UTC) e `userId`, possibilitando auditoria e ordenacao consistente.
- **Payloads flexiveis**: `POST /v1/projects` e `PUT /v1/projects/{projectId}` aceitam multiplas salas em um unico envio, permitindo cadastrar todo o projeto de uma vez.

## Estrutura de dados atualizada

### Criacao (`POST /v1/projects`)

```json
{
  "nomeProjeto": "Hospital Municipal",
  "nomeUser": "Joao Silva",
  "empresa": "Mercato",
  "itensSelec": [12, 41, 42],
  "salas": [
    { "nomeDaSala": "Laboratorio", "itens": [12, 41] },
    { "nomeDaSala": "Centro Cirurgico", "itens": [42] }
  ]
}
```

> Ainda e aceito o campo `nomeDaSala` como array, mas ele sera convertido internamente para `salas`.

### Listagem (`GET /v1/projects`)

```json
[
  {
    "id": "4fDbhRifd2QPNReWpCaj",
    "userId": "simulated-user-id-123",
    "nomeProjeto": "Hospital Municipal",
    "nomeUser": "Joao Silva",
    "empresa": "Mercato",
    "createdAt": "2025-11-19T13:42:15.215Z",
    "salas": [
      { "nomeDaSala": "Laboratorio", "itens": [12, 41] },
      { "nomeDaSala": "Centro Cirurgico", "itens": [42] }
    ]
  }
]
```

### Atualizacao (`PUT /v1/projects/{projectId}`)

Envie apenas os campos que precisam mudar. Exemplo para adicionar uma sala e renomear o projeto:

```json
{
  "nomeProjeto": "Hospital Municipal (Lote 2)",
  "salas": [
    { "nomeDaSala": "Laboratorio", "itens": [12, 41] },
    { "nomeDaSala": "Centro Cirurgico", "itens": [42] },
    { "nomeDaSala": "UTI", "itens": [77, 11] }
  ]
}
```

### Renomear apenas o nome (`PUT /v1/projects/{projectId}/name`)

```json
{ "nomeProjeto": "Novo nome do projeto" }
```

Retorna 200 com `projectId` ou 404 se o projeto nao existir (ou nao pertencer ao usuario).

### Exclusao (`DELETE /v1/projects/{projectId}`)

- Sucesso: 204 sem corpo.
- 404 quando o projeto nao existe (ou nao pertence ao usuario).

## Migracao recomendada no app

1. **Listagem**: renderize os cartoes usando `salas[]`, exibindo cada sala com sua lista de itens. Use `createdAt` para ordenar e mostrar a data na UI.
2. **Criacao/Edicao**: permita inserir varias salas antes de enviar o formulario. Cada sala deve possuir um nome e um array de IDs de itens. Envie tudo em `salas`.
3. **Compatibilidade**: apos atualizar o app, remova qualquer uso de `nomeDaSala` isolado. O backend continuara aceitando por um tempo, mas `salas` sera o padrao daqui em diante.

Com essas mudancas, o app consegue apresentar os dados completos do projeto e editar ambientes sem multiplas chamadas, deixando o fluxo mais rapido e previsivel.

## Notas rapidas para devs/IA

### O que arrumar no backend
- GET `/v1/projects` falha com `Could not deserialize object... GenericTypeIndicator`: ha registros no schema antigo. Normalizar ou remover projetos que nao respeitam: `salas` como array de objetos `{ "nomeDaSala": string, "itens": number[] }` (nada de strings soltas), `itensSelec` numerico, strings bem tipadas (`nomeProjeto`, `nomeUser`, `empresa`) e datas validas em `createdAt`/`updatedAt`.
- Garantir que GET sempre responda com `salas` normalizado; se vier legado (`nomeDaSala` sem array), converter antes da resposta.
- Permitir rascunho: POST pode chegar sem `salas` e sem `itensSelec`; salve ambos como listas vazias e recalculando `itensSelec` a partir das salas no proximo PUT.
- Novo: renomear projeto com `PUT /v1/projects/{projectId}/name` e excluir com `DELETE /v1/projects/{projectId}`; ambos validam ownership.

### Sugestoes
- Adicionar validacao server-side: 400 apenas quando `salas` esta vazio ou ha itens nao numericos; incluir detalhes no corpo.
- Criar rotina de limpeza/migracao de projetos legados para evitar erro de desserializacao.
- Logar payload recebido e campos invalidos nos 400 para facilitar suporte no app.

### Como o app consome
- Servico `services/projects.ts`:
  - `listProjects()`: GET `/v1/projects`; normaliza `salas`, `itensSelec`, datas e `userId`. Ignora erros de desserializacao para nao quebrar a UI.
  - `createProject(payload)`: POST `/v1/projects` com `{ nomeProjeto, nomeUser, empresa, salas?, itensSelec? }`. So envia `salas`/`itensSelec` quando presentes.
  - `updateProject(projectId, payload)`: PUT `/v1/projects/{id}`; ao enviar salas, usa `{ nomeDaSala, itens }` e mescla itens em `itensSelec`. Aceita `nomeDaSala` legado, mas envia apenas `salas`.
- Telas:
  - `app/(drawer)/(tabs)/novo-projeto/index.tsx`: lista projetos via `listProjects()` e usa `nomeProjeto` como canonico.
  - `app/(drawer)/(tabs)/novo-projeto/salas.tsx`: ao criar/renomear/excluir sala, chama `updateProject` com salas que tenham itens; envia `nomeProjeto`, `salas` e `itensSelec` deduplicado.
  - `app/(drawer)/(tabs)/novo-projeto/project-advanced.tsx`: monta payload de automacao com `salas` e itens selecionados por sala; usa `createAutomationProject`.

## Apendice tecnico (v1.5)

### Endpoints e metodos disponiveis
- `GET /health` - status do app e conexao com Firebase/Firestore.
- `/products` - `GET /products` (lista com filtros e paginacao) e `GET /products/{id}` (detalhe).
- `/v1/projects` - `POST` (criar), `GET` (listar), `PUT /v1/projects/{projectId}` (atualizar parcial), `PUT /v1/projects/{projectId}/name` (renomear rapido), `DELETE /v1/projects/{projectId}` (excluir).
- `POST /v1/projects/{projectId}/documents` - upload de documentos (multipart) para contextualizar a IA.
- `POST /v1/chat` - completa chats usando IA com contexto de documentos.

### Estrutura de requisicoes e respostas (por recurso)
- **Health** (`GET /health`): resposta `200` ou `500` com `{ env: "ok", dbOk: boolean, siteDbOk: boolean, message: string }`.
- **Produtos**
  - `GET /products?q&linha&categoria&limit&offset` -> `200` lista de itens e cabecalho `X-Total-Count`. Item segue `ProdutoListItemDTO` (campos principais: `productId`, `fabricante`, `linha`, `familia`, `modelo`, IOs, `protocolos`, `comunicacao[]`, `io_analogs`, `io_termistores`, `alimentacao`, etc.).
  - `GET /products/{id}` -> `200` `ProdutoDetailDTO` com mesmos campos do item e extras; `404` se nao achar.
- **Projetos**
  - `POST /v1/projects` -> body `ProjectCreateDTO`: `{ nomeProjeto, nomeUser, empresa, itensSelec: number[], salas: [{ nomeDaSala, itens: number[] }] }` (aceita alias `nomeDaSala` fora de array). Resposta `201 { projectId }` ou `400` se corpo vazio.
  - `GET /v1/projects` -> `200` `ListProjectDTO[]` com `{ id, userId, nomeProjeto, nomeUser, empresa, createdAt, salas[] }`.
  - `PUT /v1/projects/{projectId}` -> body parcial `ProjectUpdateDTO` (qualquer combinacao de `nomeProjeto`, `nomeUser`, `empresa`, `itensSelec`, `salas`). Retorna `200 { projectId }`, `400` se nada a atualizar, `404` se nao existir, `403` se usuario nao for dono.
  - `PUT /v1/projects/{projectId}/name` -> `{ nomeProjeto }` para renomear rapido. `200 { projectId }`, `404` se inexistente, `403` se sem permissao.
  - `DELETE /v1/projects/{projectId}` -> `204` sucesso; `404` nao encontrado; `403` dono errado.
- **Uploads de documentos**
  - `POST /v1/projects/{projectId}/documents` (multipart/form-data): campos de arquivo `files[]` ou `file`; opcionais `roomName`, `notes`. `201` se todos ok ou `207` com `errors[]` se algum arquivo falhar. Corpo segue `DocumentUploadResponse.Batch` com `documents[]` contendo `{ documentId, projectId, originalName, storedName, mimeType, size, uploadedAt, roomName, notes, storagePath, previewText }`.
- **Chat IA**
  - `POST /v1/chat` -> body `ChatPromptDTO`: `{ sessionId?, temperature?, messages: [{ role, content }] }`. Servidor adiciona mensagem de regra e contexto de documentos. Resposta `200` `ChatCompletionDTO` com `statusMessages[]`, `model`, `choices[]` (`message{role,content}`, `finishReason`), `usage{promptTokens,completionTokens,totalTokens}`, `createdAt`. Erros: `400` se faltar mensagem, `502` se provedor de IA falhar.

### Exemplos rapidos
- Criar projeto
```http
POST /v1/projects
Content-Type: application/json

{
  "nomeProjeto": "Hospital Municipal",
  "nomeUser": "Joao Silva",
  "empresa": "Mercato",
  "salas": [
    { "nomeDaSala": "Laboratorio", "itens": [12, 41] },
    { "nomeDaSala": "Centro Cirurgico", "itens": [42] }
  ]
}
```
- Upload de PDF ligado a uma sala
```http
POST /v1/projects/4fDbhRifd2QPNReWpCaj/documents
Content-Type: multipart/form-data
files: <arquivo.pdf>
roomName: "Laboratorio"
notes: "Layout eletrico"
```
- Chat contextualizado
```http
POST /v1/chat
Content-Type: application/json

{
  "sessionId": "sessao-123",
  "messages": [
    { "role": "user", "content": "Liste controladores com IO analogicos" }
  ],
  "temperature": 0.2
}
```

### Modulos internos (visao rapida)
- `config` - carrega env (.env/variaveis) e injeta Firestore singleton (`EnvConfig`, `FirestoreProvider`).
- `http` - recursos REST (health, products, projects, documents, chat) e `CorsFilter`.
- `infrastructure` - acesso a dados Firestore (`ProdutoViewDao`, `ProjectDao`).
- `documentation` - ingestao de uploads, indexacao e busca de contexto para IA (`DocumentationIngestionService`, `EmbeddedPdfRepository`, `DocumentationSearchService`, `DocumentChunk`).
- `services` - integracao com provedor de IA (`AiChatService`) e montagem de payloads/respostas.
- `AppServer` - bootstrap Jetty/Jersey, registra recursos e inicializa Firebase/Firestore.

### Estrutura de banco / modelo logico
- **Firestore - colecao `projeto`**
  - Campos: `userId` (string), `nomeProjeto` (string, default "Projeto sem nome"), `nomeUser` (string, default "Default"), `empresa` (string, default "mercato"), `itensSelec` (array<int> deduplicado), `nomeDaSala` (array de objetos `{ nomeDaSala: string, itens: array<int> }`), `createdAt` (Timestamp), `updatedAt` (Timestamp opcional). `salas` no DTO mapeia para `nomeDaSala` no banco.
- **Firestore - colecao de produtos** (`FIRESTORE_COLLECTION`, padrao `products`)
  - Estrutura de cada doc (campos lidos, nao escritos pela API): `product_id` (int), `fabricante`, `linha`, `familia`, `subfamilia`, `modelo`, `nome`, contagens IO (`io_di`, `io_do`, `io_ai`, `io_ao`, `io_ui`), flags (`display_integrado`, `display_remoto`, `expansao_suporta`), licenca (`licenca_tipo`, `licenca_limites_dispositivos`, `licenca_limites_pontos`), `protocolos` (array), `comunicacao[]` (`{ tipo, protocolo }`), listas de IO (`io_analogs`, `io_termistores`), `alimentacao`, `montagem`, `recursos`, `expansao_modulos`, `sensor_grandezas`, `sensor_sinal_saida`.
- **Armazenamento de documentos e indice de contexto**
  - Uploads gravados em filesystem (`DOC_STORAGE_DIR`, padrao `documentation/uploads/{projectId}/{documentId}/{arquivo}`) e indexados em `chunks.json`.
  - Cada chunk no indice segue `DocumentChunk`: `{ docId: "projectId:documentId", title, chunkIndex, text, embedding?, updatedAt, sourceUrl }`.
  - PDFs empacotados em `src/main/resources/documentation/pdfs` + `manifest.json` sao carregados no mesmo modelo para busca contextual.
