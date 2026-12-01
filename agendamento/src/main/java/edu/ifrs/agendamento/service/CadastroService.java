package edu.ifrs.agendamento.service;

import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.exceptions.CircuitBreakerOpenException;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import edu.ifrs.agendamento.client.CadastroClient;
import edu.ifrs.agendamento.payload.PetPayload;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ServiceUnavailableException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

//Integração com o micro serviço de Cadastro
@ApplicationScoped
public class CadastroService {

    static final int UNPROCESSABLE = 422;

    @Inject
    @RestClient
    CadastroClient cadastro;

    @Timeout(2500)
    @Retry(maxRetries = 2, delay = 200,
            abortOn = { WebApplicationException.class, CircuitBreakerOpenException.class })
    @CircuitBreaker(requestVolumeThreshold = 10, failureRatio = 0.5, delay = 10000,
            skipOn = WebApplicationException.class)
    @Fallback(fallbackMethod = "cadastroIndisponivel", skipOn = WebApplicationException.class)
    public PetPayload buscarPet(Long petId) {
        try {
            return cadastro.buscarPet(petId);
        } catch (WebApplicationException e) {
            int status = e.getResponse().getStatus();
            if (status == Response.Status.NOT_FOUND.getStatusCode()) {
                throw new NotFoundException("Pet " + petId + " não encontrado no cadastro");
            }
            Log.errorf("Cadastro respondeu %d ao buscar pet %d", status, petId);
            throw new WebApplicationException("Erro ao consultar o cadastro (HTTP " + status + ")",
                    Response.Status.BAD_GATEWAY);
        }
    }
    
    PetPayload cadastroIndisponivel(Long petId, Throwable causa) {
        Log.errorf("Cadastro indisponível ao buscar pet %d: %s", petId, causa.toString());
        throw new ServiceUnavailableException("Serviço de cadastro indisponível. Tente novamente em instantes.");
    }

    public PetPayload validarPetETutor(Long petId, Long tutorId) {
        PetPayload pet = buscarPet(petId);

        if (!pet.ativo()) {
            throw new ClientErrorException("Pet " + petId + " está inativo", UNPROCESSABLE);
        }
        if (pet.tutor() == null || !pet.tutor().id().equals(tutorId)) {
            throw new ClientErrorException("Pet " + petId + " não pertence ao tutor " + tutorId, UNPROCESSABLE);
        }
        if (!pet.tutor().ativo()) {
            throw new ClientErrorException("Tutor " + tutorId + " está inativo", UNPROCESSABLE);
        }
        return pet;
    }
}
