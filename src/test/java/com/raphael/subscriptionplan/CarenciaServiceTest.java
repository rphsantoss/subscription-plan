package com.raphael.subscriptionplan;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Usa o H2 de verdade, para testar também as consultas. */
@DataJpaTest
class CarenciaServiceTest {

    private static final LocalDate DIA_DA_FALHA = LocalDate.of(2027, 1, 1);

    @Autowired AssinaturaRepository assinaturas;
    @Autowired EventoProcessadoRepository eventos;

    @Test
    void eventoRepetidoDeveSerIgnorado() {
        var id = assinaturas.save(new Assinatura("ana@example.com")).getId();
        var falha = new PagamentoEvento("evt-1", id, false);
        var service = serviceNoDia(DIA_DA_FALHA);

        service.processar(falha);
        service.processar(new PagamentoEvento("evt-2", id, true));
        service.processar(falha);

        assertEquals(StatusAssinatura.ATIVA, status(id));
        assertEquals(2, eventos.count());
    }

    @Test
    void deveSuspenderSomenteDepoisDoUltimoDia() {
        var id = assinaturas.save(new Assinatura("ana@example.com")).getId();
        serviceNoDia(DIA_DA_FALHA).processar(new PagamentoEvento("evt-1", id, false));

        serviceNoDia(DIA_DA_FALHA.plusDays(7)).suspenderVencidas();
        assertEquals(StatusAssinatura.EM_CARENCIA, status(id));

        serviceNoDia(DIA_DA_FALHA.plusDays(8)).suspenderVencidas();
        assertEquals(StatusAssinatura.SUSPENSA, status(id));
    }

    @Test
    void assinaturaInexistenteDeveFalhar() {
        var evento = new PagamentoEvento("evt-1", 999L, false);

        assertThrows(IllegalStateException.class, () -> serviceNoDia(DIA_DA_FALHA).processar(evento));
    }

    private CarenciaService serviceNoDia(LocalDate dia) {
        var clock = Clock.fixed(dia.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        return new CarenciaService(assinaturas, eventos, clock);
    }

    private StatusAssinatura status(Long id) {
        return assinaturas.findById(id).orElseThrow().getStatus();
    }
}
