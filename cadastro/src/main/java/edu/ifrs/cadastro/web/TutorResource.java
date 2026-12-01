package edu.ifrs.cadastro.web;

import java.util.List;

import edu.ifrs.cadastro.payload.PetRequest;
import edu.ifrs.cadastro.payload.TutorRequest;
import edu.ifrs.cadastro.model.Pet;
import edu.ifrs.cadastro.model.Tutor;
import edu.ifrs.cadastro.seguranca.Perfis;
import jakarta.annotation.security.RolesAllowed;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Response;

/**Endpoints dos tutores*/
@Path("/api/tutores")
@RolesAllowed({ Perfis.ADMIN, Perfis.RECEPCAO }) 
public class TutorResource {

    /**a requisição eh valida mas quebra uma regra de negocio. */
    static final int UNPROCESSABLE = 422;
    
    @POST
    @Transactional
    public Response criar(@Valid TutorRequest req) {
        if (Tutor.count("email", req.email()) > 0) {
            throw new ClientErrorException("Já existe tutor com o email " + req.email(),
                    Response.Status.CONFLICT);
        }
        Tutor tutor = new Tutor();
        tutor.nome = req.nome();
        tutor.telefone = req.telefone();
        tutor.email = req.email();
        tutor.persist();
        return Response.status(Response.Status.CREATED).entity(tutor).build();
    }

    @GET
    @Path("/{id}")
    public Tutor buscar(@PathParam("id") Long id) {
        return buscarOu404(id);
    }
    
    @GET
    public List<Tutor> listar(@QueryParam("nome") String nome) {
        if (nome == null || nome.isBlank()) {
            return Tutor.listAll();
        }
        return Tutor.list("lower(nome) like ?1", "%" + nome.toLowerCase() + "%");
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Tutor atualizar(@PathParam("id") Long id, @Valid TutorRequest req) {
        Tutor tutor = buscarOu404(id);
        if (Tutor.count("email = ?1 and id <> ?2", req.email(), id) > 0) {
            throw new ClientErrorException("Já existe tutor com o email " + req.email(),
                    Response.Status.CONFLICT);
        }
        tutor.nome = req.nome();
        tutor.telefone = req.telefone();
        tutor.email = req.email();
        return tutor;
    }

    @PATCH
    @Path("/{id}/inativar")
    @Transactional
    @RolesAllowed(Perfis.ADMIN) 
        public Tutor inativar(@PathParam("id") Long id) {
        Tutor tutor = buscarOu404(id);
        tutor.ativo = false;
        return tutor;
    }

    @POST
    @Path("/{id}/pets")
    @Transactional
    public Response criarPet(@PathParam("id") Long id, @Valid PetRequest req) {
        Tutor tutor = buscarOu404(id);
        if (!tutor.ativo) {
            throw new ClientErrorException("Tutor " + id + " está inativo", UNPROCESSABLE);
        }
        Pet pet = new Pet();
        pet.tutor = tutor;
        PetResource.copiar(req, pet);
        pet.persist();
        return Response.status(Response.Status.CREATED).entity(pet).build();
    }

    @GET
    @Path("/{id}/pets")
    public List<Pet> listarPets(@PathParam("id") Long id) {
        buscarOu404(id);
        return Pet.list("tutor.id", id);
    }

    private Tutor buscarOu404(Long id) {
        return Tutor.<Tutor>findByIdOptional(id)
                .orElseThrow(() -> new NotFoundException("Tutor " + id + " não encontrado"));
    }
}
