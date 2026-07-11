package br.com.frameflow.application.consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSender;

class NotificationConsumerTest {

    @Test
    void shouldConvertFailureEventIntoEmail() throws Exception {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        MimeMessage message = new MimeMessage(Session.getInstance(new Properties()));
        when(mailSender.createMimeMessage()).thenReturn(message);
        NotificationConsumer consumer = new NotificationConsumer(
                new ObjectMapper().findAndRegisterModules(), mailSender, "no-reply@frameflow.local"
        );
        String payload = """
                {
                  "eventId":"11111111-1111-1111-1111-111111111111",
                  "eventType":"VIDEO_PROCESSING_FAILED",
                  "videoJobId":"22222222-2222-2222-2222-222222222222",
                  "userId":"33333333-3333-3333-3333-333333333333",
                  "recipientEmail":"usuario@frameflow.local",
                  "filename":"video.mp4",
                  "reason":"ffmpeg falhou",
                  "occurredAt":"2026-07-08T22:00:00-03:00"
                }
                """;

        consumer.consume(payload);

        verify(mailSender).send(message);
        assertThat(message.getSubject()).contains("video.mp4");
        assertThat(message.getRecipients(Message.RecipientType.TO))
                .containsExactly(new InternetAddress("usuario@frameflow.local"));
    }
}