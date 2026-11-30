package alocaufsc.domain.mappers;

import alocaufsc.domain.entities.User;
import alocaufsc.domain.socialsystem.ConversationSummary;
import alocaufsc.domain.socialsystem.Message;
import alocaufsc.domain.socialsystem.MessageInfo;
import alocaufsc.entrypoint.DTO.ConversationResponse;
import alocaufsc.entrypoint.DTO.MessageRequest;
import alocaufsc.entrypoint.DTO.MessageResponse;
import alocaufsc.technicalservices.persistence.FacadeDbRest;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class MessageMapper {
    private final FacadeDbRest facadeDbRest;

    MessageMapper(FacadeDbRest facadeDbRest) { this.facadeDbRest = facadeDbRest; }

    public MessageInfo toInfo(MessageRequest request) {
        if (request == null) return null;
        return new MessageInfo(request.eventId(), request.recipientId(), request.content());
    }

    public MessageResponse toResponse(Message m, User viewer) {
        return toResponse(m, viewer, new HashMap<>());
    }

    /** Converte a lista consultando o nome de cada remetente uma única vez. */
    public List<MessageResponse> toResponseList(List<Message> messages, User viewer) {
        Map<String, String> names = new HashMap<>();
        return messages.stream().map(m -> toResponse(m, viewer, names)).toList();
    }

    public ConversationResponse toConversationResponse(ConversationSummary c, User viewer) {
        Message last = c.lastMessage();
        return new ConversationResponse(
                c.event().getId(), c.event().getTitle(),
                c.otherUser().getId(), c.otherUser().getFullName(),
                c.viewerIsOrganizer(),
                last.getContent(), last.getSentAt(), last.isSentBy(viewer),
                c.unreadCount());
    }

    public List<ConversationResponse> toConversationResponseList(List<ConversationSummary> conversations, User viewer) {
        return conversations.stream().map(c -> toConversationResponse(c, viewer)).toList();
    }

    private MessageResponse toResponse(Message m, User viewer, Map<String, String> names) {
        String senderId = m.getSenderRef().getId();
        String senderName = names.computeIfAbsent(senderId, id ->
                facadeDbRest.findUserById(id).map(User::getFullName).orElse("Usuário removido"));

        return new MessageResponse(
                m.getId(), m.getEventRef().getId(),
                senderId, senderName, m.getRecipientRef().getId(),
                m.getContent(), m.getSentAt(), m.isRead(), m.isSentBy(viewer));
    }
}
