package edu.ifrs.agendamento.payload;

import java.time.DayOfWeek;
import java.time.LocalTime;

import jakarta.validation.constraints.NotNull;

public record DisponibilidadeRequest(
        @NotNull(message = "diaSemana é obrigatório") DayOfWeek diaSemana,
        @NotNull(message = "horaInicio é obrigatória") LocalTime horaInicio,
        @NotNull(message = "horaFim é obrigatória") LocalTime horaFim) {
}
