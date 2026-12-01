package edu.ifrs.agendamento.client;

import org.eclipse.microprofile.rest.client.annotation.RegisterClientHeaders;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import edu.ifrs.agendamento.payload.PetPayload;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;

//REST Client para o micro serviço de Cadastro 
@RegisterRestClient(configKey = "cadastro")
@RegisterClientHeaders 
@ApplicationScoped
public interface CadastroClient {
    
    @GET
    @Path("/api/pets/{id}")
    PetPayload buscarPet(@PathParam("id") Long id);

       @GET
    @Path("/q/health/live")
    Response saude();
}
