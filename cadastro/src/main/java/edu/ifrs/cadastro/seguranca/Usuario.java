package edu.ifrs.cadastro.seguranca;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/*usuario que pode fazer login (funcionário da clínica)*/
@Entity
public class Usuario extends PanacheEntityBase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, unique = true)
    public String login;

    /** Hash bcrypt da senha(em hash, nao em texto). */
    @Column(nullable = false)
    public String senhaHash;
    
    @Column(nullable = false)
    public String perfil;
}