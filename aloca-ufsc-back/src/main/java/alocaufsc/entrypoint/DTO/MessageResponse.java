package alocaufsc.entrypoint.DTO;

import java.time.LocalDateTime;

public record MessageResponse(String id, String eventId, String senderId, String senderName, String recipientId,
                              String content, LocalDateTime sentAt, boolean read, boolean mine) {}
