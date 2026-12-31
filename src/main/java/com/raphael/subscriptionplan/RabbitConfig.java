package com.raphael.subscriptionplan;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "pagamentos";
    public static final String FILA = "pagamentos.processar";
    public static final String DLQ = "pagamentos.processar.dlq";
    public static final String FILA_EMAIL = "pagamentos.email";
    public static final String DLQ_EMAIL = "pagamentos.email.dlq";
    public static final String ROUTING_KEY = "pagamento.atualizado";

    @Bean
    DirectExchange pagamentosExchange() {
        return new DirectExchange(EXCHANGE);
    }

    /** Mensagem rejeitada depois das tentativas vai para a DLQ, pela exchange padrão (""). */
    @Bean
    Queue pagamentosFila() {
        return QueueBuilder.durable(FILA)
                .deadLetterExchange("")
                .deadLetterRoutingKey(DLQ)
                .build();
    }

    @Bean
    Queue pagamentosDlq() {
        return QueueBuilder.durable(DLQ).build();
    }

    @Bean
    Binding pagamentosBinding(Queue pagamentosFila, DirectExchange pagamentosExchange) {
        return BindingBuilder.bind(pagamentosFila).to(pagamentosExchange).with(ROUTING_KEY);
    }

    @Bean
    Queue emailFila() {
        return QueueBuilder.durable(FILA_EMAIL)
                .deadLetterExchange("")
                .deadLetterRoutingKey(DLQ_EMAIL)
                .build();
    }

    @Bean
    Queue emailDlq() {
        return QueueBuilder.durable(DLQ_EMAIL).build();
    }

    /** Mesma exchange e mesma routing key: cada fila recebe a sua cópia do aviso. */
    @Bean
    Binding emailBinding(Queue emailFila, DirectExchange pagamentosExchange) {
        return BindingBuilder.bind(emailFila).to(pagamentosExchange).with(ROUTING_KEY);
    }

    @Bean
    MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
