package edu.ifrs.agendamento.erro;

import org.jboss.resteasy.reactive.RestResponse;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;

public class ErroMapper {
    @ServerExceptionMapper
    public RestResponse<Erro> mapear(WebApplicationException e) {
        int status = e.getResponse().getStatus();
        return RestResponse.ResponseBuilder.<Erro>create(status)
                .entity(new Erro(status, e.getMessage()))
                .type(MediaType.APPLICATION_JSON_TYPE)
                .build();
    }
}
