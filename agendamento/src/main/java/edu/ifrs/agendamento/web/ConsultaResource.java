package edu.ifrs.agendamento.web;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

import edu.ifrs.agendamento.payload.*;
import edu.ifrs.agendamento.model.Consulta;
import edu.ifrs.agendamento.service.ConsultaService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Response;

@Path("/api/consultas")
@RolesAllowed({ "admin", "recepcao" })
public class ConsultaResource {

    @Inject
    ConsultaService service;

    @POST
    public Response agendar(@Valid ConsultaRequest req) {
        Consulta consulta = service.agendar(req);
        return Response.status(Response.Status.CREATED).entity(consulta).build();
    }

    @GET
    @Path("/{id}")
    public Consulta buscar(@PathParam("id") Long id) {
        return Consulta.<Consulta>findByIdOptional(id)
                .orElseThrow(() -> new NotFoundException("Consulta " + id + " não encontrada"));
    }

    @PUT
    @Path("/{id}/reagendar")
    public Consulta reagendar(@PathParam("id") Long id, @Valid ReagendamentoRequest req) {
        return service.reagendar(id, req.inicio());
    }

    @PATCH
    @Path("/{id}/cancelar")
    public Consulta cancelar(@PathParam("id") Long id) {
        return service.cancelar(id);
    }

    @GET
    public List<Consulta> listarPorData(@QueryParam("data") LocalDate data,
            @QueryParam("veterinarioId") Long veterinarioId) {
        if (data == null) {
            throw new BadRequestException("Parâmetro 'data' é obrigatório (AAAA-MM-DD)");
        }
        Map<String, Object> params = new HashMap<>();
        params.put("ini", data.atStartOfDay());
        params.put("fim", data.plusDays(1).atStartOfDay());

        String query = "inicio >= :ini and inicio < :fim";
        if (veterinarioId != null) {
            query += " and veterinario.id = :vet";
            params.put("vet", veterinarioId);
        }
        return Consulta.list(query + " order by inicio", params);
    }
}
