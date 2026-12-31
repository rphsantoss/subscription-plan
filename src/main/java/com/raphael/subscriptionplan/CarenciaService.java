package com.raphael.subscriptionplan;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;

@Service
public class CarenciaService {

    private static final Logger log = LoggerFactory.getLogger(CarenciaService.class);

    private final AssinaturaRepository assinaturas;
    private final EventoProcessadoRepository eventos;
    private final Clock clock;

    public CarenciaService(AssinaturaRepository assinaturas, EventoProcessadoRepository eventos, Clock clock) {
        this.assinaturas = assinaturas;
        this.eventos = eventos;
        this.clock = clock;
    }

    /** O carimbo do evento e a mudança na assinatura são salvos juntos, ou nenhum dos dois. */
    @Transactional
    public void processar(PagamentoEvento evento) {
        // O prefixo separa este carimbo do carimbo do e-mail, que trata o mesmo evento.
        var carimbo = "carencia:" + evento.id();
        if (eventos.existsById(carimbo)) {
            log.info("Evento repetido ignorado evento={}", evento.id());
            return;
        }
        eventos.save(new EventoProcessado(carimbo));

        var assinatura = assinaturas.findById(evento.assinaturaId())
                .orElseThrow(() -> new IllegalStateException(
                        "Assinatura não encontrada: " + evento.assinaturaId()));

        if (evento.aprovado()) {
            assinatura.registrarPagamento();
        } else {
            assinatura.registrarFalha(LocalDate.now(clock));
        }

        log.info("Pagamento processado evento={} assinatura={} status={}",
                evento.id(), assinatura.getId(), assinatura.getStatus());
    }

    @Scheduled(cron = "${carencia.cron}", zone = "America/Sao_Paulo")
    @Transactional
    public void suspenderVencidas() {
        int total = assinaturas.suspenderVencidas(LocalDate.now(clock));
        log.info("Assinaturas suspensas por fim da carência total={}", total);
    }
}
