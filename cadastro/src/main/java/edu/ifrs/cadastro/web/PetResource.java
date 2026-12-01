package edu.ifrs.cadastro.web;

import edu.ifrs.cadastro.payload.PetRequest;
import edu.ifrs.cadastro.model.Pet;
import edu.ifrs.cadastro.seguranca.Perfis;
import jakarta.annotation.security.RolesAllowed;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;

//endpoints de um pet específico (/api/pets/{id})
@Path("/api/pets")
@RolesAllowed({ Perfis.ADMIN, Perfis.RECEPCAO })
public class PetResource {

    /*endpoint que o micro serviço de Agendamento chama (via REST Client) para validar se o pet e o tutor existem, 
    estão ativos e se o pet pertence ao tutor informado.*/
    @GET
    @Path("/{id}")
    public Pet buscar(@PathParam("id") Long id) {
        return buscarOu404(id);
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Pet atualizar(@PathParam("id") Long id, @Valid PetRequest req) {
        Pet pet = buscarOu404(id);
        copiar(req, pet);
        return pet;
    }

    @PATCH
    @Path("/{id}/inativar")
    @Transactional
    public Pet inativar(@PathParam("id") Long id) {
        Pet pet = buscarOu404(id);
        pet.ativo = false;
        return pet;
    }

    static void copiar(PetRequest req, Pet pet) {
        pet.nome = req.nome();
        pet.especie = req.especie();
        pet.raca = req.raca();
        pet.dataNascimento = req.dataNascimento();
    }

    private Pet buscarOu404(Long id) {
        return Pet.<Pet>findByIdOptional(id)
                .orElseThrow(() -> new NotFoundException("Pet " + id + " não encontrado"));
    }
}
