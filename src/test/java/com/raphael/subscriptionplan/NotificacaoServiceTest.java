package com.raphael.subscriptionplan;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@DataJpaTest
class NotificacaoServiceTest {

    private static final LocalDate DIA_DA_FALHA = LocalDate.of(2027, 1, 1);

    @Autowired AssinaturaRepository assinaturas;
    @Autowired EventoProcessadoRepository eventos;

    private final JavaMailSender mailSender = mock(JavaMailSender.class);

    @Test
    void avisoRepetidoDeveEnviarUmEmailSo() {
        var evento = new PagamentoEvento("evt-1", novaAssinatura().getId(), false);

        // A carência já tratou o mesmo evento, e isso não pode impedir o e-mail.
        new CarenciaService(assinaturas, eventos, noDia(0)).processar(evento);
        service().avisarFalha(evento);
        service().avisarFalha(evento);

        verificarEmails(1);
    }

    @Test
    void pagamentoAprovadoNaoDeveEnviarEmail() {
        service().avisarFalha(new PagamentoEvento("evt-1", novaAssinatura().getId(), true));

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void lembreteDeveSairUmaVezApartirDoQuintoDia() {
        var assinatura = novaAssinatura();
        assinatura.registrarFalha(DIA_DA_FALHA);
        assinaturas.saveAndFlush(assinatura);

        lembreteNoDia(4);
        verificarEmails(0);

        lembreteNoDia(5);
        lembreteNoDia(6);
        verificarEmails(1);
    }

    private Assinatura novaAssinatura() {
        return assinaturas.save(new Assinatura("ana@example.com"));
    }

    private NotificacaoService service() {
        return new NotificacaoService(assinaturas, eventos, mailSender);
    }

    private void lembreteNoDia(int dia) {
        new LembreteJob(assinaturas, service(), noDia(dia)).enviarLembretes();
    }

    private Clock noDia(int dia) {
        return Clock.fixed(DIA_DA_FALHA.plusDays(dia).atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
    }

    private void verificarEmails(int total) {
        verify(mailSender, times(total)).send(any(SimpleMailMessage.class));
    }
}
