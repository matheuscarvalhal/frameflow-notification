package br.com.frameflow.infrastructure.notification;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ProcessingFailedEvent(
        UUID eventId,
        String eventType,
        UUID videoJobId,
        UUID userId,
        String recipientEmail,
        String filename,
        String reason,
        OffsetDateTime occurredAt
) {
}