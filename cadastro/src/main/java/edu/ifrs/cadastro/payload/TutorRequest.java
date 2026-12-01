package edu.ifrs.cadastro.payload;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** json recebido para criar/atualizar um tutor */
public record TutorRequest(
        @NotBlank(message = "nome é obrigatório") String nome,
        String telefone,
        @NotBlank(message = "email é obrigatório") @Email(message = "email inválido") String email) {
}
