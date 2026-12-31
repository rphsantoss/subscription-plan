package com.raphael.subscriptionplan;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class PagamentoConsumers {

    private final CarenciaService carenciaService;

    public PagamentoConsumers(CarenciaService carenciaService) {
        this.carenciaService = carenciaService;
    }

    /** Se lançar exceção, o Spring tenta de novo; esgotadas as tentativas, a mensagem vai para a DLQ. */
    @RabbitListener(queues = RabbitConfig.FILA)
    public void aoReceberPagamento(PagamentoEvento evento) {
        carenciaService.processar(evento);
    }
}
