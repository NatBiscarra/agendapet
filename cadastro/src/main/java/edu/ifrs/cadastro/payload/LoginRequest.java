package edu.ifrs.cadastro.payload;

import jakarta.validation.constraints.NotBlank;

/** corpo do login. Ex.: {"login":"recepcao","senha":"recepcao123"} */
public record LoginRequest(
        @NotBlank(message = "login é obrigatório") String login,
        @NotBlank(message = "senha é obrigatória") String senha) {
}
