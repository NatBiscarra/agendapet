package edu.ifrs.cadastro.model;

import java.time.LocalDate;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/**Cada pet pertence a um tutor (Tutor 1:N Pet). O relacionamento fica só do lado do Pet (ManyToOne). 
 */
@Entity
public class Pet extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public String nome;

    @Column(nullable = false)
    public String especie;

    public String raca;

    public LocalDate dataNascimento;

    public boolean ativo = true;

    /*no json do pet é o "consultar pet e seu tutor */
    @ManyToOne(optional = false)
    @JoinColumn(name = "tutor_id")
    public Tutor tutor;
}
