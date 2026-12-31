package com.raphael.subscriptionplan;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;

@Component
public class LembreteJob {

    private static final Logger log = LoggerFactory.getLogger(LembreteJob.class);

    /** Prazo de 7 dias, lembrete no dia 5: faltam 2. */
    private static final int DIAS_ANTES_DO_FIM = 2;

    private final AssinaturaRepository assinaturas;
    private final NotificacaoService notificacaoService;
    private final Clock clock;

    public LembreteJob(AssinaturaRepository assinaturas, NotificacaoService notificacaoService, Clock clock) {
        this.assinaturas = assinaturas;
        this.notificacaoService = notificacaoService;
        this.clock = clock;
    }

    /** Busca um intervalo, e não só o dia 5: se o job falhar num dia, o seguinte recupera. */
    @Scheduled(cron = "${lembrete.cron}", zone = "America/Sao_Paulo")
    public void enviarLembretes() {
        var hoje = LocalDate.now(clock);
        var pendentes = assinaturas.findByStatusAndCarenciaAteBetween(
                StatusAssinatura.EM_CARENCIA, hoje, hoje.plusDays(DIAS_ANTES_DO_FIM));

        for (var assinatura : pendentes) {
            try {
                notificacaoService.lembrarFimDaCarencia(assinatura);
            } catch (RuntimeException e) {
                // Um e-mail com erro não pode impedir os demais.
                log.error("Falha ao enviar lembrete assinatura={}", assinatura.getId(), e);
            }
        }
    }
}
