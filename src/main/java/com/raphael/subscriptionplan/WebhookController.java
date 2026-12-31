package com.raphael.subscriptionplan;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/webhooks/pagamentos")
public class WebhookController {

    private final RabbitTemplate rabbitTemplate;

    public WebhookController(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /** 202: o aviso foi aceito, mas ainda será processado pelo consumidor. */
    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void receber(@RequestBody PagamentoEvento evento) {
        if (evento.id() == null || evento.id().isBlank() || evento.assinaturaId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "id e assinaturaId são obrigatórios");
        }
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY, evento);
    }
}
