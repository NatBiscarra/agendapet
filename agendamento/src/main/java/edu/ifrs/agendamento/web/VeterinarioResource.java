package edu.ifrs.agendamento.web;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import edu.ifrs.agendamento.payload.*;
import edu.ifrs.agendamento.model.*;
import edu.ifrs.agendamento.service.ConsultaService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Response;

//endpoint de veterinarios e seus horarios de atendimento
@Path("/api/veterinarios")
@RolesAllowed({ "admin", "recepcao" })
public class VeterinarioResource {

    static final int UNPROCESSABLE = 422;

    @Inject
    ConsultaService consultaService;

    @POST
    @Transactional
    @RolesAllowed("admin") 
    public Response criar(@Valid VeterinarioRequest req) {
        Veterinario vet = new Veterinario();
        vet.nome = req.nome();
        vet.especialidade = req.especialidade();
        vet.persist();
        return Response.status(Response.Status.CREATED).entity(vet).build();
    }

    @GET
    public List<Veterinario> listar() {
        return Veterinario.listAll();
    }

    @GET
    @Path("/{id}")
    public Veterinario buscar(@PathParam("id") Long id) {
        return buscarOu404(id);
    }

    @PATCH
    @Path("/{id}/inativar")
    @Transactional
    @RolesAllowed("admin") // só administração mexe no cadastro de veterinários
    public Veterinario inativar(@PathParam("id") Long id) {
        Veterinario vet = buscarOu404(id);
        vet.ativo = false;
        return vet;
    }


    @POST
    @Path("/{id}/disponibilidades")
    @Transactional
    @RolesAllowed("admin") 
    public Response criarDisponibilidade(@PathParam("id") Long id, @Valid DisponibilidadeRequest req) {
        Veterinario vet = buscarOu404(id);
        if (!req.horaInicio().isBefore(req.horaFim())) {
            throw new ClientErrorException("horaInicio deve ser antes de horaFim", UNPROCESSABLE);
        }

        long sobrepostos = Disponibilidade.count(
                "veterinario.id = ?1 and diaSemana = ?2 and horaInicio < ?3 and horaFim > ?4",
                id, req.diaSemana(), req.horaFim(), req.horaInicio());
        if (sobrepostos > 0) {
            throw new ClientErrorException("Intervalo sobrepõe outra disponibilidade de " + req.diaSemana(),
                    Response.Status.CONFLICT);
        }
        Disponibilidade d = new Disponibilidade();
        d.veterinario = vet;
        d.diaSemana = req.diaSemana();
        d.horaInicio = req.horaInicio();
        d.horaFim = req.horaFim();
        d.persist();
        return Response.status(Response.Status.CREATED).entity(d).build();
    }


    @GET
    @Path("/{id}/disponibilidades")
    public List<Disponibilidade> listarDisponibilidades(@PathParam("id") Long id) {
        buscarOu404(id);
        return Disponibilidade.<Disponibilidade>list("veterinario.id", id).stream()
                .sorted(Comparator.comparing((Disponibilidade d) -> d.diaSemana)
                        .thenComparing(d -> d.horaInicio))
                .toList();
    }

    @GET
    @Path("/{id}/horarios")
    public List<HorarioPayload> horarios(@PathParam("id") Long id, @QueryParam("data") LocalDate data) {
        if (data == null) {
            throw new BadRequestException("Parâmetro 'data' é obrigatório (AAAA-MM-DD)");
        }
        return consultaService.horariosLivres(id, data);
    }

    static Veterinario buscarOu404(Long id) {
        return Veterinario.<Veterinario>findByIdOptional(id)
                .orElseThrow(() -> new NotFoundException("Veterinário " + id + " não encontrado"));
    }
}
