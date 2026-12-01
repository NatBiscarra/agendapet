package edu.ifrs.cadastro.payload;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;

/**
 * Corpo (JSON) recebido para criar/atualizar um pet.
 * A data segue o formato ISO: "2020-05-31".
 */
public record PetRequest(
        @NotBlank(message = "nome é obrigatório") String nome,
        @NotBlank(message = "especie é obrigatória") String especie, String raca,
        @PastOrPresent(message = "dataNascimento não pode estar no futuro") LocalDate dataNascimento) {
}
