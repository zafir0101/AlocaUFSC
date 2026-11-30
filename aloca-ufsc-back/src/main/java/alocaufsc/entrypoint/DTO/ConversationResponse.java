package alocaufsc.entrypoint.DTO;

import java.time.LocalDateTime;

/**
 * @param organizer se o usuário autenticado é o organizador do evento desta conversa
 */
public record ConversationResponse(String eventId, String eventTitle, String otherUserId, String otherUserName,
                                   boolean organizer, String lastMessage, LocalDateTime lastMessageAt,
                                   boolean lastMessageMine, long unreadCount) {}
