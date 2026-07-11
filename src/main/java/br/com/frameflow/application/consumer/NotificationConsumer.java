package br.com.frameflow.application.consumer;

import br.com.frameflow.infrastructure.notification.ProcessingFailedEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "frameflow.notification.enabled", havingValue = "true")
public class NotificationConsumer {

    private final ObjectMapper objectMapper;
    private final JavaMailSender mailSender;
    private final String sender;

    public NotificationConsumer(
            ObjectMapper objectMapper,
            JavaMailSender mailSender,
            @Value("${frameflow.notification.sender:no-reply@frameflow.local}") String sender
    ) {
        this.objectMapper = objectMapper;
        this.mailSender = mailSender;
        this.sender = sender;
    }

    @KafkaListener(
            topics = "${frameflow.messaging.notification.topic:frameflow.notification.requested}",
            containerFactory = "notificationKafkaListenerContainerFactory"
    )
    public void consume(String payload) throws JsonProcessingException, MessagingException {
        ProcessingFailedEvent event = objectMapper.readValue(payload, ProcessingFailedEvent.class);
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");
        helper.setFrom(sender);
        helper.setTo(event.recipientEmail());
        helper.setSubject("FrameFlow: falha no processamento de " + event.filename());
        helper.setText("""
                Nao foi possivel processar o video %s.

                Motivo: %s
                Identificador: %s

                Acesse o FrameFlow para consultar os detalhes ou tentar novamente.
                """.formatted(event.filename(), event.reason(), event.videoJobId()));
        mailSender.send(message);
    }
}