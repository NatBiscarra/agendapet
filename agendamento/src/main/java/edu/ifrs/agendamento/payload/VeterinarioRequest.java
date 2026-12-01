package edu.ifrs.agendamento.payload;

import jakarta.validation.constraints.NotBlank;

public record VeterinarioRequest( @NotBlank(message = "nome é obrigatório") String nome, String especialidade) {
}
