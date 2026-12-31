package com.raphael.subscriptionplan;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDate;

@Entity
public class Assinatura {

    private static final int DIAS_DE_CARENCIA = 7;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String email;

    @Enumerated(EnumType.STRING)
    private StatusAssinatura status = StatusAssinatura.ATIVA;

    private LocalDate carenciaAte;

    protected Assinatura() {
        // exigido pelo JPA
    }

    public Assinatura(String email) {
        this.email = email;
    }

    public void registrarFalha(LocalDate hoje) {
        // Só a primeira falha abre o prazo; as seguintes não o estendem.
        if (status == StatusAssinatura.ATIVA) {
            status = StatusAssinatura.EM_CARENCIA;
            carenciaAte = hoje.plusDays(DIAS_DE_CARENCIA);
        }
    }

    public void registrarPagamento() {
        if (status != StatusAssinatura.CANCELADA) {
            status = StatusAssinatura.ATIVA;
            carenciaAte = null;
        }
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public StatusAssinatura getStatus() { return status; }
    public LocalDate getCarenciaAte() { return carenciaAte; }
}
