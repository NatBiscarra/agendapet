package edu.ifrs.cadastro.model;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**Tutor de um ou mais pets.*/
@Entity
public class Tutor extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public String nome;

    public String telefone;

    @Column(nullable = false, unique = true)
    public String email;

    /*em vez de apagar, marca como inativo */
    public boolean ativo = true;
}
