package edu.ifrs.cadastro.payload;

/* Resposta do login.*/
public record TokenResponse(String token, long expiraEmSegundos) {
}
