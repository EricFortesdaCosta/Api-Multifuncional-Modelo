# Automação do Projeto Avançado

Este documento descreve como o app móvel deve interagir com a API para criar projetos, enviar documentos e permitir que a IA monte o kit de equipamentos. O objetivo é garantir que os dados cheguem corretamente até o Firestore (informações do projeto) e ao repositório de documentação (plantas, memoriais, listas de pontos).

## Visão Geral do Fluxo

1. **Criação do projeto** (`POST /v1/projects`): salva os dados básicos do solicitante e a lista inicial de produtos selecionados pelo consultor.
2. **Upload de documentos** (`POST /v1/projects/{projectId}/documents`): recebe plantas, memoriais, listas de pontos etc. para alimentar o mecanismo de contexto da IA.
3. **Chat com IA** (`POST /v1/chat`): utiliza o projeto e os documentos anexados para gerar a recomendação no formato “Nome do Projeto / Sala / IDs”.

O app móvel deve seguir a ordem acima: primeiro criar o projeto, depois anexar os arquivos e, somente então, abrir o chat para solicitar o projeto automatizado.

---

## 1. Endpoint de Criação de Projeto

- **URL**: `POST /v1/projects`
- **Body (JSON)** — `ProjectCreateDTO`:

```json
{
  "nomeUser": "João Silva",
  "empresa": "Hospital Municipal",
  "itensSelec": [12, 41, 42, 56, 11]
}
```

- **Resposta** (`201 Created`):

```json
{
  "projectId": "4fDbhRifd2QPNReWpCaj"
}
```

### Como é salvo

O `ProjectResource` chama `ProjectDao.criarProjeto`, que insere um documento na coleção `projects` do Firestore:

```json
{
  "userId": "simulated-user-id-123",   // substituir pelo usuário autenticado
  "nomeUser": "João Silva",
  "empresa": "Hospital Municipal",
  "itensSelec": [12, 41, 42, 56, 11],
  "createdAt": <timestamp do Firestore>
}
```

> **Importante**: o projeto só será consumido pelo app se ele guardar o `projectId` retornado. Esse ID também será usado nos uploads e no chat para vincular o contexto certo.

---

## 2. Upload de Documentos

- **URL**: `POST /v1/projects/{projectId}/documents`
- **Headers**: `Content-Type: multipart/form-data` + headers de autenticação.
- **Campos aceitos**:
  - `files`: um ou mais arquivos (PDF, imagens, planilhas etc.). O app pode enviar vários `files` dentro do mesmo formulário.
  - `roomName` *(opcional)*: sala/ambiente ao qual o lote de arquivos pertence.
  - `notes` *(opcional)*: observações úteis (ex.: “planta com legenda de pontos, revisar sala 3”).

### Exemplo (React Native)

```ts
const form = new FormData();
docs.forEach(file => {
  form.append('files', {
    uri: file.uri,
    name: file.name ?? `doc-${Date.now()}.pdf`,
    type: file.type ?? 'application/pdf'
  });
});
form.append('roomName', currentRoom);
form.append('notes', userNotes);

await fetch(`${API_URL}/v1/projects/${projectId}/documents`, {
  method: 'POST',
  headers: { Authorization: `Bearer ${token}` },
  body: form
});
```

### Resposta

- `201 Created` se todos foram processados com sucesso.
- `207 Multi-Status` quando parte dos arquivos falha (o corpo inclui `errors[]` explicando).

```json
{
  "documents": [
    {
      "documentId": "784cebd0-707a-4f30-9d58-634f53cdfd88",
      "projectId": "4fDbhRifd2QPNReWpCaj",
      "originalName": "planta-sala3.pdf",
      "storedName": "planta-sala3.pdf",
      "mimeType": "application/pdf",
      "size": 1532890,
      "roomName": "Sala de Laboratório",
      "notes": "verificar pontos extras",
      "uploadedAt": "2025-11-14T13:00:42Z",
      "storagePath": "/var/.../documentation/uploads/4fDbhRifd2QPNReWpCaj/784c.../planta-sala3.pdf",
      "previewText": "1. Planta baixa ... (primeiros 400 caracteres)"
    }
  ],
  "errors": []
}
```

### Persistência

1. **Filesystem**: `DocumentationIngestionService` salva o arquivo em `documentation/uploads/<projectId>/<documentId>/<filename>`. O diretório pode ser alterado pela env `DOC_STORAGE_DIR`.
2. **Índice JSON**: o serviço mantém `documentation/uploads/chunks.json` com os metadados e o texto extraído via Apache Tika.
3. **Memória**: os `DocumentChunk`s dinâmicos são mesclados pelo `DocumentationSearchService` com os manuais embarcados, garantindo que a IA consulte primeiro os arquivos do usuário.

---

## 3. Consulta da IA

O endpoint `POST /v1/chat` já inclui três etapas automáticas:

1. Insere o prompt base (`PromptTemplateProvider.baseInstructions()`).
2. Injeta o contexto buscado em `DocumentationSearchService` (novos uploads + PDFs nativos).
3. Segmenta respostas com status `["Procurando documento", "Lendo documento ..."]` para exibir no app.

Quando os documentos enviados contêm sala e observações, esses dados ficam visíveis no texto que alimenta a IA, permitindo que ela retorne estrutura do tipo:

```
Nome do Projeto: Hospital Municipal
Sala: Laboratório
    Produtos: 12, 41, 42, 56, 11
Sala: Centro Cirúrgico x3
    Produtos: 31, 77, 11
```

---

## Boas Práticas no App

1. **Sincronizar estados**: depois de cada upload, atualize a tela com o `previewText` e o `uploadedAt` retornados para que o usuário saiba quais arquivos já foram processados.
2. **Retentativas**: se a API retornar `207`, reenvie apenas os arquivos listados em `errors`. Cada mensagem já aponta qual nome falhou.
3. **Tamanho dos arquivos**: a API aceita qualquer tipo, mas para melhor OCR limite cada arquivo a ~15 MB no app (ZIP quando necessário).
4. **Autenticação**: substitua o `userId` fixo em `ProjectResource` assim que o login estiver pronto; o app deve enviar o token para que a API use o ID real.

Com esses passos, o app móvel consegue registrar o projeto, anexar toda a documentação necessária no banco de dados e acionar a IA para gerar a proposta automatizada. Qualquer nova tela ou status (“documentos recebidos”, “analisando necessidades”, “separando equipamentos”, “proposta gerada”) pode se basear nos retornos desses endpoints.
---

## Novos endpoints de projetos

- `GET /v1/projects`: retorna todos os projetos do usuario com os campos `nomeUser`, `empresa`, `itensSelec` e o novo agrupamento `salas`.
- `PUT /v1/projects/{projectId}`: permite atualizar qualquer um dos campos do projeto (inclusive `salas`). Envie apenas o que deseja alterar.
- Campo `salas`: organiza os produtos por ambiente para que o app possa exibir/editar por sala.

```json
{
  "nomeUser": "Joao Silva",
  "empresa": "Hospital Municipal",
  "itensSelec": [12, 41, 42, 56, 11],
  "salas": [
    { "nome": "Laboratorio", "itens": [12, 41, 42] },
    { "nome": "Centro Cirurgico", "itens": [31, 77, 11] }
  ]
}
```
