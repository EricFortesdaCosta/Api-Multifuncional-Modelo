package com.mercatoApi.http;

import com.mercatoApi.http.dto.ProdutoDetailDTO;
import com.mercatoApi.http.dto.ProdutoListItemDTO;
import com.mercatoApi.infrastructure.ProdutoViewDao;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/products")
@Produces(MediaType.APPLICATION_JSON)
public class ProdutosResource {

    private final ProdutoViewDao dao = new ProdutoViewDao();

    @GET
    public Response listar(
            @QueryParam("q") String q,
            @QueryParam("linha") String linha,
            @QueryParam("categoria") String categoria,
            @QueryParam("limit") @DefaultValue("100") int limit,
            @QueryParam("offset") @DefaultValue("0") int offset) {
        try {
            List<ProdutoListItemDTO> itens = dao.listar(q, linha, categoria, limit, offset);
            int total = dao.contarTotal(q, linha, categoria);

            return Response.ok(itens)
                    .header("X-Total-Count", total)
                    .build();
        } catch (Exception e) {
            return Response.serverError().entity("{\"error\":\"" + e.getMessage() + "\"}").build();
        }
    }

    @GET
    @Path("/{id}")
    public Response detalhe(@PathParam("id") int id) {
        try {
            ProdutoDetailDTO dto = dao.buscarPorId(id);
            if (dto == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"error\":\"produto não encontrado\"}").build();
            }
            return Response.ok(dto).build();
        } catch (Exception e) {
            return Response.serverError().entity("{\"error\":\"" + e.getMessage() + "\"}").build();
        }
    }
}
