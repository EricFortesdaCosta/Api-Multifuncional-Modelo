package com.mercatoApi.infrastructure;

import io.github.cdimascio.dotenv.Dotenv;
import com.google.cloud.firestore.*;
import com.mercatoApi.config.FirestoreProvider;
import com.mercatoApi.http.dto.ProdutoDetailDTO;
import com.mercatoApi.http.dto.ProdutoListItemDTO;

import java.util.List;
import java.util.concurrent.ExecutionException;

public class ProdutoViewDao {

    private final String collectionName;

    public ProdutoViewDao() {
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
        this.collectionName = dotenv.get("FIRESTORE_COLLECTION", "products");
    }

    private CollectionReference getCollection() {
        Firestore db = FirestoreProvider.get();
        return db.collection(collectionName);
    }

    public List<ProdutoListItemDTO> listar(String q, String linha, String categoria, int limit, int offset) throws ExecutionException, InterruptedException {
        Query query = buildFilteredQuery(q, linha, categoria);

        // O filtro 'q' (busca textual) é mais complexo no Firestore e não será implementado nesta etapa
        // para manter a simplicidade. Uma solução seria usar um serviço de busca como o Algolia.

        // Aplica paginação
        List<QueryDocumentSnapshot> documents = query.limit(limit).offset(offset).get().get().getDocuments();

        // Converte a lista de documentos para a lista de DTOs automaticamente
        return documents.stream()
                .map(doc -> doc.toObject(ProdutoListItemDTO.class))
                .toList();
    }

    public int contarTotal(String q, String linha, String categoria) throws ExecutionException, InterruptedException {
        // Usando agregações do Firestore para contar, que é muito mais eficiente.
        // Isso não lê todos os documentos, apenas retorna a contagem.
        Query query = buildFilteredQuery(q, linha, categoria);
        AggregateQuerySnapshot snapshot = query.count().get().get();
        return (int) snapshot.getCount();
    }

    public ProdutoDetailDTO buscarPorId(int id) throws ExecutionException, InterruptedException {
        // No Firestore, os IDs de documento são Strings. A busca será feita pelo campo 'product_id' que é um número.
        Query query = getCollection().whereEqualTo("product_id", id).limit(1);
        List<QueryDocumentSnapshot> documents = query.get().get().getDocuments();

        if (!documents.isEmpty()) {
            // Converte o documento para o DTO automaticamente
            return documents.get(0).toObject(ProdutoDetailDTO.class);
        }
        return null;
    }

    /**
     * Constrói a query com os filtros, para ser reutilizada na listagem e na contagem.
     */
    private Query buildFilteredQuery(String q, String linha, String categoria) {
        Query query = getCollection(); // Começa com a coleção inteira

        // Adiciona filtros se eles existirem
        if (linha != null && !linha.isBlank()) {
            query = query.whereEqualTo("linha", linha);
        }
        if (categoria != null && !categoria.isBlank()) {
            // Supondo que 'categoria' no seu app filtra pelo campo 'familia' no banco
            query = query.whereEqualTo("familia", categoria);
        }

        // Para criar queries compostas (com mais de um whereEqualTo),
        // o Firestore pode exigir a criação de um índice.
        // Se você receber um erro no console com um link, basta clicar nele para criar o índice.

        // A busca por texto 'q' não é implementada aqui.

        return query;
    }
}
