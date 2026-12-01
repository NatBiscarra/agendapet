package edu.ifrs.agendamento.model;

import java.time.DayOfWeek;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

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
 * Intervalo regular de atendimento de um veterinário em um dia da semana.
 * Ex.: veterinário 1, MONDAY, 08:00 até 12:00.
 *
 * <p>{@link DayOfWeek} é o enum do próprio Java (MONDAY, TUESDAY...). Usá-lo
 * facilita: {@code data.getDayOfWeek()} já devolve o mesmo tipo.</p>
 */
@Entity
public class Disponibilidade extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    /** Não vai para o JSON (a disponibilidade já é listada dentro do veterinário). */
    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "veterinario_id")
    public Veterinario veterinario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public DayOfWeek diaSemana;

    @Column(nullable = false)
    public LocalTime horaInicio;

    @Column(nullable = false)
    public LocalTime horaFim;
}
