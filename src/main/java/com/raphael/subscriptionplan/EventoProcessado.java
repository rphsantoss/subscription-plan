package com.raphael.subscriptionplan;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/** Carimbo de "já li": a chave primária impede registrar o mesmo aviso duas vezes. */
@Entity
public class EventoProcessado {

    @Id
    private String id;

    protected EventoProcessado() {
        // exigido pelo JPA
    }

    public EventoProcessado(String id) {
        this.id = id;
    }

    public String getId() { return id; }
}
