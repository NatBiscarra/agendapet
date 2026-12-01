package edu.ifrs.agendamento.health;

import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Liveness;

//"o processo está vivo?". Se responder DOWN, o docker reinicia a aplicaçao. 
@Liveness
public class Live implements HealthCheck {

    @Override
    public HealthCheckResponse call() {
        return HealthCheckResponse.up("Agendamento está vivo");
    }
}
