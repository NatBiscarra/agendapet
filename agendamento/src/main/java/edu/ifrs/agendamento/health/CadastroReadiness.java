package edu.ifrs.agendamento.health;

import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Readiness;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import edu.ifrs.agendamento.client.CadastroClient;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/*informa que o cadastro esta disponivel
 Fica down quando o cadastro cai- possivel ver pq os os agendamentos estão falhando
 */
@Readiness
@ApplicationScoped
public class CadastroReadiness implements HealthCheck {

    @Inject
    @RestClient
    CadastroClient cadastro;

    @Override
    public HealthCheckResponse call() {
        try {
            int status = cadastro.saude().getStatus();
            return HealthCheckResponse.named("Serviço de cadastro")
                    .status(status == 200)
                    .withData("httpStatus", status)
                    .build();
        } catch (Exception e) {
            return HealthCheckResponse.named("Serviço de cadastro")
                    .down()
                    .withData("erro", e.getMessage())
                    .build();
        }
    }
}
