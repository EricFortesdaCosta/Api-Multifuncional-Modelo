package com.mercatoApi.infrastructure;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import com.google.api.core.ApiFuture;
import com.google.cloud.Timestamp;
import com.google.cloud.firestore.CollectionReference;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.Query;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.mercatoApi.config.FirestoreProvider;
import com.mercatoApi.http.dto.ListProjectDTO;
import com.mercatoApi.http.dto.ProjectCreateDTO;
import com.mercatoApi.http.dto.ProjectRoomDTO;
import com.mercatoApi.http.dto.ProjectUpdateDTO;

public class ProjectDao {

    private CollectionReference getCollection() {
        Firestore db = FirestoreProvider.get();
        return db.collection("projeto"); // nome da colecao definida
    }

    /**
     * Cria um novo projeto no Firestore.
     * @param projectData Os dados do projeto vindos da API.
     * @param userId O ID do usuario logado.
     * @return O ID do projeto criado no Firestore.
     */
    public String criarProjeto(ProjectCreateDTO projectData, String userId)
            throws ExecutionException, InterruptedException {
        List<ProjectRoomDTO> salasNormalizadas = normalizeRooms(projectData.getSalas());

        Map<String, Object> newProject = new HashMap<>();
        newProject.put("userId", userId);
        newProject.put("nomeProjeto", normalizeNomeProjeto(projectData.getNomeProjeto()));
        newProject.put("nomeUser", normalizeNomeUser(projectData.getNomeUser()));
        newProject.put("empresa", normalizeEmpresa(projectData.getEmpresa()));
        newProject.put("itensSelec", normalizeItensSelec(projectData.getItensSelec(), salasNormalizadas));
        newProject.put("nomeDaSala", serializeRooms(salasNormalizadas));
        newProject.put("createdAt", Timestamp.now());

        ApiFuture<DocumentReference> future = getCollection().add(newProject);
        DocumentReference documentReference = future.get();

        System.out.println("Projeto criado com o ID: " + documentReference.getId());
        return documentReference.getId();
    }

    public List<ListProjectDTO> listarProjetos(String userId) throws ExecutionException, InterruptedException {
        Query query = getCollection();
        if (userId != null && !userId.isBlank()) {
            query = query.whereEqualTo("userId", userId);
        }
        query = query.orderBy("createdAt", Query.Direction.DESCENDING);

        List<QueryDocumentSnapshot> documents = query.get().get().getDocuments();
        List<ListProjectDTO> projetos = new ArrayList<>();

        for (QueryDocumentSnapshot doc : documents) {
            ListProjectDTO dto = new ListProjectDTO();
            dto.setId(doc.getId());
            dto.setNomeProjeto(doc.getString("nomeProjeto"));
            dto.setNomeUser(doc.getString("nomeUser"));
            dto.setEmpresa(doc.getString("empresa"));
            dto.setUserId(doc.getString("userId"));
            Timestamp createdAt = doc.getTimestamp("createdAt");
            dto.setCreatedAt(createdAt != null ? createdAt.toDate().toInstant() : null);
            List<?> rawRooms = doc.get("salas", List.class);
            if (rawRooms == null) {
                rawRooms = doc.get("nomeDaSala", List.class);
            }
            dto.setSalas(mapRooms(rawRooms));
            projetos.add(dto);
        }

        return projetos;
    }

    public boolean atualizarProjeto(String projectId, ProjectUpdateDTO dados, String userId)
            throws ExecutionException, InterruptedException {
        if (dados == null || !dados.hasUpdates()) {
            return false;
        }

        DocumentReference ref = getCollection().document(projectId);
        DocumentSnapshot snapshot = ref.get().get();
        if (!snapshot.exists()) {
            return false;
        }

        if (userId != null && !userId.isBlank()) {
            String owner = snapshot.getString("userId");
            if (owner != null && !owner.equals(userId)) {
                throw new SecurityException("Usuario sem permissao para alterar este projeto");
            }
        }

        Map<String, Object> updates = new HashMap<>();
        if (dados.getNomeProjeto() != null) {
            updates.put("nomeProjeto", normalizeNomeProjeto(dados.getNomeProjeto()));
        }
        if (dados.getNomeUser() != null) {
            updates.put("nomeUser", normalizeNomeUser(dados.getNomeUser()));
        }
        if (dados.getEmpresa() != null) {
            updates.put("empresa", normalizeEmpresa(dados.getEmpresa()));
        }
        List<ProjectRoomDTO> salasNormalizadas = null;
        if (dados.getSalas() != null) {
            salasNormalizadas = normalizeRooms(dados.getSalas());
            updates.put("nomeDaSala", serializeRooms(salasNormalizadas));
        }
        if (dados.getItensSelec() != null) {
            updates.put("itensSelec", normalizeItensSelec(dados.getItensSelec(), salasNormalizadas));
        } else if (salasNormalizadas != null) {
            updates.put("itensSelec", normalizeItensSelec(null, salasNormalizadas));
        }
        updates.put("updatedAt", Timestamp.now());

        ref.update(updates).get();
        return true;
    }

    public boolean renomearProjeto(String projectId, String novoNome, String userId)
            throws ExecutionException, InterruptedException {
        if (novoNome == null || novoNome.isBlank()) {
            return false;
        }
        DocumentReference ref = getCollection().document(projectId);
        DocumentSnapshot snapshot = ref.get().get();
        if (!snapshot.exists()) {
            return false;
        }
        if (userId != null && !userId.isBlank()) {
            String owner = snapshot.getString("userId");
            if (owner != null && !owner.equals(userId)) {
                throw new SecurityException("Usuario sem permissao para alterar este projeto");
            }
        }
        Map<String, Object> updates = new HashMap<>();
        updates.put("nomeProjeto", normalizeNomeProjeto(novoNome));
        updates.put("updatedAt", Timestamp.now());
        ref.update(updates).get();
        return true;
    }

    public boolean excluirProjeto(String projectId, String userId)
            throws ExecutionException, InterruptedException {
        DocumentReference ref = getCollection().document(projectId);
        DocumentSnapshot snapshot = ref.get().get();
        if (!snapshot.exists()) {
            return false;
        }
        if (userId != null && !userId.isBlank()) {
            String owner = snapshot.getString("userId");
            if (owner != null && !owner.equals(userId)) {
                throw new SecurityException("Usuario sem permissao para excluir este projeto");
            }
        }
        ref.delete().get();
        return true;
    }

    private List<ProjectRoomDTO> normalizeRooms(List<ProjectRoomDTO> salas) {
        if (salas == null) {
            return new ArrayList<>();
        }
        List<ProjectRoomDTO> normalizadas = new ArrayList<>();
        for (ProjectRoomDTO sala : salas) {
            if (sala == null) {
                continue;
            }
            ProjectRoomDTO room = new ProjectRoomDTO();
            room.setNomeDaSala(sala.getNomeDaSala());
            room.setItens(sala.getItens());
            normalizadas.add(room);
        }
        return normalizadas;
    }

    private ArrayList<Integer> normalizeItensSelec(List<Integer> itensSelec, List<ProjectRoomDTO> salas) {
        LinkedHashSet<Integer> merged = new LinkedHashSet<>();
        if (itensSelec != null) {
            for (Integer item : itensSelec) {
                if (item != null) {
                    merged.add(item);
                }
            }
        }
        if (merged.isEmpty() && salas != null) {
            for (ProjectRoomDTO sala : salas) {
                if (sala == null || sala.getItens() == null) {
                    continue;
                }
                for (Integer item : sala.getItens()) {
                    if (item != null) {
                        merged.add(item);
                    }
                }
            }
        }
        return new ArrayList<>(merged);
    }

    private List<Map<String, Object>> serializeRooms(List<ProjectRoomDTO> salas) {
        if (salas == null) {
            return new ArrayList<>();
        }
        List<Map<String, Object>> serialized = new ArrayList<>();
        for (ProjectRoomDTO sala : salas) {
            if (sala == null) {
                continue;
            }
            Map<String, Object> room = new HashMap<>();
            room.put("nomeDaSala", sala.getNomeDaSala());
            room.put("itens", sala.getItens());
            serialized.add(room);
        }
        return serialized;
    }

    @SuppressWarnings("unchecked")
    private List<ProjectRoomDTO> mapRooms(List<?> rawRooms) {
        if (rawRooms == null) {
            return List.of();
        }
        List<ProjectRoomDTO> salas = new ArrayList<>();
        for (Object raw : rawRooms) {
            if (raw instanceof Map) {
                Map<String, Object> roomMap = (Map<String, Object>) raw;
                ProjectRoomDTO room = new ProjectRoomDTO();
                Object nome = roomMap.getOrDefault("nomeDaSala", roomMap.get("nome"));
                room.setNomeDaSala(nome != null ? nome.toString() : null);
                room.setItens(toIntegerArrayList((List<?>) roomMap.get("itens")));
                salas.add(room);
            }
        }
        return salas;
    }

    private String normalizeNomeProjeto(String nomeProjeto) {
        return (nomeProjeto == null || nomeProjeto.isBlank()) ? "Projeto sem nome" : nomeProjeto;
    }

    private String normalizeNomeUser(String nomeUser) {
        return (nomeUser == null || nomeUser.isBlank()) ? "Default" : nomeUser;
    }

    private String normalizeEmpresa(String empresa) {
        return (empresa == null || empresa.isBlank()) ? "mercato" : empresa;
    }

    private ArrayList<Integer> toIntegerArrayList(List<?> source) {
        if (source == null) {
            return null;
        }
        ArrayList<Integer> list = new ArrayList<>();
        for (Object item : source) {
            if (item instanceof Number) {
                list.add(((Number) item).intValue());
            }
        }
        return list;
    }
}
