package edu.ifrs.agendamento.payload;

import java.time.LocalDateTime;

//horário livre para agendamento
public record HorarioPayload(LocalDateTime inicio, LocalDateTime fim) {
}
