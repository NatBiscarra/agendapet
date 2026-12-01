package edu.ifrs.agendamento.payload;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

public record ReagendamentoRequest(@NotNull(message = "inicio é obrigatório") @Future(message = "inicio deve estar no futuro") LocalDateTime inicio) {
}
