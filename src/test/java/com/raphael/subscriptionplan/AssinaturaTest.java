package com.raphael.subscriptionplan;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class AssinaturaTest {

    @Test
    void novaFalhaNaoDeveEstenderCarencia() {
        var assinatura = new Assinatura("ana@example.com");

        assinatura.registrarFalha(LocalDate.of(2027, 1, 1));
        assinatura.registrarFalha(LocalDate.of(2027, 1, 3));

        assertEquals(StatusAssinatura.EM_CARENCIA, assinatura.getStatus());
        assertEquals(LocalDate.of(2027, 1, 8), assinatura.getCarenciaAte());
    }

    @Test
    void pagamentoNaCarenciaDeveReativar() {
        var assinatura = new Assinatura("ana@example.com");
        assinatura.registrarFalha(LocalDate.of(2027, 1, 1));

        assinatura.registrarPagamento();

        assertEquals(StatusAssinatura.ATIVA, assinatura.getStatus());
        assertNull(assinatura.getCarenciaAte());
    }
}
