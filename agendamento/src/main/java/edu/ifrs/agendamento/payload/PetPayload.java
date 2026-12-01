package edu.ifrs.agendamento.payload;

public record PetPayload(Long id, String nome, boolean ativo, TutorDTO tutor) {
    public record TutorDTO(Long id, String nome, boolean ativo) {
    }
}
