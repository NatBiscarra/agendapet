package edu.ifrs.cadastro.health;

import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Liveness;

//"o processo está vivo?". Se responder DOWN, o orquestrador docker reinicia a aplicação.
@Liveness
public class Live implements HealthCheck {

    @Override
    public HealthCheckResponse call() {
        return HealthCheckResponse.up("Cadastro está vivo");
    }
}