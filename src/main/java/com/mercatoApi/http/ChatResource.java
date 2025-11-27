package com.mercatoApi.http;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.mercatoApi.docs.chat.PromptTemplateProvider;
import com.mercatoApi.documentation.DocumentChunk;
import com.mercatoApi.documentation.DocumentationSearchService;
import com.mercatoApi.documentation.SearchResult;
import com.mercatoApi.http.dto.ChatCompletionDTO;
import com.mercatoApi.http.dto.ChatPromptDTO;
import com.mercatoApi.services.AiChatService;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/v1/chat")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ChatResource {

    private final AiChatService ai = new AiChatService();
    private final DocumentationSearchService docSearch = new DocumentationSearchService();

    @POST
    public Response completar(ChatPromptDTO prompt) {
        try {
            List<String> status = new ArrayList<>();
            status.add("Procurando documento");

            prependBaseInstructions(prompt);
            enrichWithContext(prompt, status);
            ChatCompletionDTO result = ai.completar(prompt);
            result.setStatusMessages(status);
            return Response.ok(result).build();

        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", e.getMessage()))
                    .build();

        } catch (IOException e) {
            return Response.status(Response.Status.BAD_GATEWAY)
                    .entity(Map.of("error", "Falha ao contatar provedor de IA", "details", e.getMessage()))
                    .build();
        }
    }

    private void prependBaseInstructions(ChatPromptDTO prompt) {
        if (prompt.getMessages() == null || prompt.getMessages().isEmpty()) {
            throw new IllegalArgumentException("Menssagem Obrigatória");
        }
        ChatPromptDTO.MessageDTO regras = new ChatPromptDTO.MessageDTO();
        regras.setRole("system");
        regras.setContent(PromptTemplateProvider.baseInstructions());
        prompt.getMessages().add(0, regras);
    }

    private void enrichWithContext(ChatPromptDTO prompt, List<String> status) {
        List<SearchResult> context = docSearch.buscarContexto(prompt);
        if (context.isEmpty()) {
            status.add("Nenhum documento encontrado");
            return;
        }

        StringBuilder builder = new StringBuilder("Contexto:\n");
        int idx = 1;
        for (SearchResult result : context) {
            DocumentChunk chunk = result.getChunk();
            status.add("Lendo documento " + chunk.getTitle());
            builder.append(idx++)
                   .append(") ")
                   .append(chunk.getTitle())
                   .append(" - ")
                   .append(chunk.getText())
                   .append("\n");
        }

        ChatPromptDTO.MessageDTO contexto = new ChatPromptDTO.MessageDTO();
        contexto.setRole("system");
        contexto.setContent(builder.toString().trim());
        prompt.getMessages().add(1, contexto);
    }
}
