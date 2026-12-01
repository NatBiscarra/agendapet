package edu.ifrs.agendamento.model;

import java.time.LocalDateTime;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/**
 * Consulta agendada.
 *
 * <p>{@code petId} e {@code tutorId} são apenas NÚMEROS: pet e tutor moram no
 * banco do outro micro serviço (Cadastro), então não existe chave estrangeira
 * para eles aqui ("referência lógica", como diz a proposta). Já o veterinário
 * está neste mesmo banco, então usamos {@code @ManyToOne}.</p>
 */
@Entity
public class Consulta extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long petId;

    @Column(nullable = false)
    public Long tutorId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "veterinario_id")
    public Veterinario veterinario;

    @Column(nullable = false)
    public LocalDateTime inicio;

    @Column(nullable = false)
    public LocalDateTime fim;

    public String motivo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public StatusConsulta status = StatusConsulta.AGENDADA;
}
