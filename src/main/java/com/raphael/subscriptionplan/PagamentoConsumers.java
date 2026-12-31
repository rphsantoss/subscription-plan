package com.raphael.subscriptionplan;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class PagamentoConsumers {

    private final CarenciaService carenciaService;

    private final NotificacaoService notificacaoService;

    public PagamentoConsumers(CarenciaService carenciaService, NotificacaoService notificacaoService) {
        this.carenciaService = carenciaService;
        this.notificacaoService = notificacaoService;
    }

    /** Se lançar exceção, o Spring tenta de novo; esgotadas as tentativas, a mensagem vai para a DLQ. */
    @RabbitListener(queues = RabbitConfig.FILA)
    public void aoReceberPagamento(PagamentoEvento evento) {
        carenciaService.processar(evento);
    }

    /** Fila própria: se o e-mail falhar, a carência não é afetada. */
    @RabbitListener(queues = RabbitConfig.FILA_EMAIL)
    public void aoNotificarPagamento(PagamentoEvento evento) {
        notificacaoService.avisarFalha(evento);
    }
}
