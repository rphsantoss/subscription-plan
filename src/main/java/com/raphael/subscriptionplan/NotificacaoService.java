package com.raphael.subscriptionplan;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;

@Service
public class NotificacaoService {

    private static final Logger log = LoggerFactory.getLogger(NotificacaoService.class);
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final AssinaturaRepository assinaturas;
    private final EventoProcessadoRepository eventos;
    private final JavaMailSender mailSender;

    public NotificacaoService(AssinaturaRepository assinaturas, EventoProcessadoRepository eventos,
                              JavaMailSender mailSender) {
        this.assinaturas = assinaturas;
        this.eventos = eventos;
        this.mailSender = mailSender;
    }

    /**
     * Não cita a data limite: a carência é aplicada por outro consumidor, em paralelo,
     * e pode ainda não estar salva.
     */
    @Transactional
    public void avisarFalha(PagamentoEvento evento) {
        if (evento.aprovado()) {
            return;
        }
        var assinatura = assinaturas.findById(evento.assinaturaId())
                .orElseThrow(() -> new IllegalStateException(
                        "Assinatura não encontrada: " + evento.assinaturaId()));

        enviarUmaVez("email:" + evento.id(), assinatura, "Seu pagamento falhou",
                "Não conseguimos cobrar sua assinatura. Atualize o pagamento na sua conta; o prazo aparece lá.");
    }

    @Transactional
    public void lembrarFimDaCarencia(Assinatura assinatura) {
        var limite = assinatura.getCarenciaAte();
        enviarUmaVez("lembrete:" + assinatura.getId() + ":" + limite, assinatura, "Seu prazo está acabando",
                "Regularize o pagamento até " + limite.format(DATA) + " para não perder o acesso.");
    }

    /** Se o envio falhar, o carimbo é desfeito junto com a transação e dá para tentar de novo. */
    private void enviarUmaVez(String carimbo, Assinatura assinatura, String assunto, String texto) {
        if (eventos.existsById(carimbo)) {
            log.info("E-mail repetido ignorado carimbo={}", carimbo);
            return;
        }
        eventos.saveAndFlush(new EventoProcessado(carimbo));

        var mensagem = new SimpleMailMessage();
        mensagem.setFrom("assinaturas@example.com");
        mensagem.setTo(assinatura.getEmail());
        mensagem.setSubject(assunto);
        mensagem.setText(texto);
        mailSender.send(mensagem);

        log.info("E-mail enviado carimbo={} assinatura={}", carimbo, assinatura.getId());
    }
}
