package edu.ifrs.agendamento.payload;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

public record ConsultaRequest(
        @NotNull(message = "petId é obrigatório") Long petId,
        @NotNull(message = "tutorId é obrigatório") Long tutorId,
        @NotNull(message = "veterinarioId é obrigatório") Long veterinarioId,
        @NotNull(message = "inicio é obrigatório") @Future(message = "inicio deve estar no futuro") LocalDateTime inicio,
        String motivo) {
}
