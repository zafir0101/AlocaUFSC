package alocaufsc.domain.socialsystem;

import alocaufsc.domain.allocationsystem.Allocation;
import alocaufsc.domain.allocationsystem.AllocationStatus;
import alocaufsc.domain.entities.User;
import alocaufsc.domain.eventsystem.Event;
import alocaufsc.domain.eventsystem.EventDetails;
import alocaufsc.domain.eventsystem.EventService;
import alocaufsc.domain.eventsystem.EventStatus;
import alocaufsc.technicalservices.persistence.FacadeDbRest;
import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class SocialService {
    public static final int MAX_TITLE_LENGTH = 100;
    public static final int MAX_DESCRIPTION_LENGTH = 2000;
    public static final int MAX_PHOTO_URL_LENGTH = 2048;
    public static final int MAX_MESSAGE_LENGTH = 2000;

    private final FacadeDbRest facadeDbRest;
    private final EventService eventService;

    public SocialService(FacadeDbRest facadeDbRest, EventService eventService) {
        this.facadeDbRest = facadeDbRest;
        this.eventService = eventService;
    }

    // ------------------------------------------------------------------
    // Publicações e feed
    // ------------------------------------------------------------------

    public synchronized PublicationDetails createPublication(User u, PublicationInfo info) {
        ensureUser(u);
        validate(info);

        Event event = findEvent(info.eventId());
        if (!event.isCreatedBy(u)) {
            throw new SecurityException("Apenas o organizador do evento pode publicá-lo.");
        }
        ensurePublishable(event);
        if (facadeDbRest.findPublicationByEventId(event.getId()).isPresent()) {
            throw new IllegalStateException("Este evento já possui uma publicação.");
        }

        Publication publication = new Publication(UUID.randomUUID().toString(), AggregateReference.to(event.getId()),
                info.title().trim(), blankToNull(info.description()), blankToNull(info.photoUrl()), LocalDateTime.now());
        facadeDbRest.savePublication(publication);
        return toDetails(u, publication, event);
    }

    /** Eventos do usuário que ainda podem receber uma publicação. */
    public List<EventDetails> getPublishableEvents(User u) {
        ensureUser(u);
        return facadeDbRest.findEventsByCreator(u.getId()).stream()
                .filter(this::isPublishable)
                .filter(e -> facadeDbRest.findPublicationByEventId(e.getId()).isEmpty())
                .sorted(Comparator.comparing(e -> e.getPeriod().start()))
                .map(eventService::toDetails)
                .toList();
    }

    /**
     * Feed centralizado: publicações de eventos ativos que ainda não terminaram,
     * das mais recentes para as mais antigas. Com {@code query}, filtra por título,
     * descrição, local ou organizador (sem diferenciar acentos e maiúsculas).
     */
    public List<PublicationDetails> getFeed(User u, String query) {
        ensureUser(u);
        String normalizedQuery = normalize(query);

        return facadeDbRest.findAllPublications().stream()
                .flatMap(p -> facadeDbRest.findEventById(p.getEventRef().getId())
                        .filter(this::isVisibleInFeed)
                        .map(e -> toDetails(u, p, e))
                        .stream())
                .filter(d -> normalizedQuery.isEmpty() || matches(d, normalizedQuery))
                .sorted(Comparator.comparing((PublicationDetails d) -> d.publication().getCreatedAt()).reversed())
                .toList();
    }

    // ------------------------------------------------------------------
    // Mensagens privadas
    // ------------------------------------------------------------------

    public Message sendMessage(User sender, MessageInfo info) {
        ensureUser(sender);
        validate(info);

        if (sender.getId().equals(info.recipientId())) {
            throw new IllegalArgumentException("Você não pode enviar mensagens para si mesmo.");
        }
        Event event = findEvent(info.eventId());
        User recipient = facadeDbRest.findUserById(info.recipientId())
                .orElseThrow(() -> new NoSuchElementException("Destinatário não encontrado."));

        boolean senderIsOrganizer = event.isCreatedBy(sender);
        boolean recipientIsOrganizer = event.isCreatedBy(recipient);
        if (!senderIsOrganizer && !recipientIsOrganizer) {
            throw new SecurityException("As mensagens devem ser trocadas com o organizador do evento.");
        }
        if (senderIsOrganizer && !isParticipant(event, recipient)) {
            throw new SecurityException("Você só pode enviar mensagens a participantes deste evento.");
        }

        Message message = new Message(UUID.randomUUID().toString(), AggregateReference.to(event.getId()),
                AggregateReference.to(sender.getId()), AggregateReference.to(recipient.getId()),
                info.content().trim(), LocalDateTime.now());
        return facadeDbRest.saveMessage(message);
    }

    /** Histórico de conversas do usuário, da mais recente para a mais antiga. */
    public List<ConversationSummary> getConversations(User u) {
        ensureUser(u);
        Map<String, List<Message>> byConversation = facadeDbRest.findMessagesByParticipant(u.getId()).stream()
                .collect(Collectors.groupingBy(m -> m.getEventRef().getId() + "|" + m.otherParticipantId(u)));

        return byConversation.values().stream()
                .flatMap(messages -> toSummary(u, messages).stream())
                .sorted(Comparator.comparing((ConversationSummary c) -> c.lastMessage().getSentAt()).reversed())
                .toList();
    }

    public List<Message> getConversation(User u, String eventId, String otherUserId) {
        ensureUser(u);
        ensureConversationAccess(u, findEvent(eventId), otherUserId);
        return facadeDbRest.findConversation(eventId, u.getId(), otherUserId);
    }

    /** Confirma a leitura de todas as mensagens recebidas pelo usuário nesta conversa. */
    public void markConversationAsRead(User u, String eventId, String otherUserId) {
        ensureUser(u);
        ensureConversationAccess(u, findEvent(eventId), otherUserId);
        facadeDbRest.findConversation(eventId, u.getId(), otherUserId).stream()
                .filter(m -> m.isAddressedTo(u) && !m.isRead())
                .forEach(m -> {
                    m.confirmRead();
                    facadeDbRest.saveMessage(m);
                });
    }

    public Message markAsRead(User u, String messageId) {
        ensureUser(u);
        Message message = facadeDbRest.findMessageById(messageId)
                .orElseThrow(() -> new NoSuchElementException("Mensagem não encontrada."));
        if (!message.involves(u)) {
            throw new SecurityException("Apenas os participantes da conversa podem acessar esta mensagem.");
        }
        if (!message.isAddressedTo(u)) {
            throw new IllegalArgumentException("Apenas o destinatário pode confirmar a leitura da mensagem.");
        }
        message.confirmRead();
        return facadeDbRest.saveMessage(message);
    }

    public long countUnreadMessages(User u) {
        ensureUser(u);
        return facadeDbRest.countUnreadMessages(u.getId());
    }

    // ------------------------------------------------------------------
    // Regras auxiliares
    // ------------------------------------------------------------------

    private PublicationDetails toDetails(User viewer, Publication publication, Event event) {
        return new PublicationDetails(publication, eventService.toDetails(event),
                eventService.isRegistered(viewer, event.getId()), event.isCreatedBy(viewer),
                eventService.countRegistrations(event.getId()));
    }

    private Optional<ConversationSummary> toSummary(User viewer, List<Message> messages) {
        Message last = messages.stream().max(Comparator.comparing(Message::getSentAt)).orElseThrow();
        long unread = messages.stream().filter(m -> m.isAddressedTo(viewer) && !m.isRead()).count();

        Optional<Event> event = facadeDbRest.findEventById(last.getEventRef().getId());
        Optional<User> other = facadeDbRest.findUserById(last.otherParticipantId(viewer));
        if (event.isEmpty() || other.isEmpty()) return Optional.empty();

        return Optional.of(new ConversationSummary(event.get(), other.get(), event.get().isCreatedBy(viewer),
                last, unread));
    }

    /** Somente o par organizador/participante de um evento forma uma conversa. */
    private void ensureConversationAccess(User u, Event event, String otherUserId) {
        if (otherUserId == null || otherUserId.isBlank()) {
            throw new IllegalArgumentException("Informe com quem é a conversa.");
        }
        if (u.getId().equals(otherUserId)) {
            throw new IllegalArgumentException("Não existe conversa de um usuário consigo mesmo.");
        }
        String organizerId = event.getCreatorRef().getId();
        if (!organizerId.equals(u.getId()) && !organizerId.equals(otherUserId)) {
            throw new SecurityException("Você não tem acesso a esta conversa.");
        }
    }

    /**
     * Participante = inscrito no evento ou alguém que já iniciou conversa com o organizador
     * sobre ele (permite tirar dúvidas antes de se inscrever).
     */
    private boolean isParticipant(Event event, User user) {
        if (eventService.isRegistered(user, event.getId())) return true;
        String organizerId = event.getCreatorRef().getId();
        return facadeDbRest.findConversation(event.getId(), organizerId, user.getId()).stream()
                .anyMatch(m -> m.isSentBy(user));
    }

    private boolean isPublishable(Event event) {
        if (event.getStatus() != EventStatus.ACTIVE || event.getAllocationRef() == null) return false;
        if (!event.getPeriod().end().isAfter(LocalDateTime.now())) return false;
        return facadeDbRest.findAllocationById(event.getAllocationRef().getId())
                .map(Allocation::getStatus)
                .filter(status -> status == AllocationStatus.APPROVED)
                .isPresent();
    }

    private void ensurePublishable(Event event) {
        if (!isPublishable(event)) {
            throw new IllegalStateException(
                    "Só é possível publicar eventos ativos, com alocação aprovada e que ainda não terminaram.");
        }
    }

    private boolean isVisibleInFeed(Event event) {
        return event.getStatus() == EventStatus.ACTIVE && event.getPeriod().end().isAfter(LocalDateTime.now());
    }

    private boolean matches(PublicationDetails d, String normalizedQuery) {
        EventDetails ed = d.event();
        String haystack = Stream.of(
                        d.publication().getTitle(), d.publication().getDescription(),
                        ed.event().getTitle(), ed.event().getDescription(),
                        ed.hasVenue() ? ed.venue().getName() : null,
                        ed.hasVenue() ? ed.venue().getLocation() : null,
                        ed.creator().getFullName())
                .filter(Objects::nonNull)
                .map(this::normalize)
                .collect(Collectors.joining(" "));
        return haystack.contains(normalizedQuery);
    }

    private Event findEvent(String eventId) {
        if (eventId == null || eventId.isBlank()) {
            throw new IllegalArgumentException("Selecione o evento.");
        }
        return facadeDbRest.findEventById(eventId)
                .orElseThrow(() -> new NoSuchElementException("Evento não encontrado."));
    }

    private void validate(PublicationInfo info) {
        if (info == null) {
            throw new IllegalArgumentException("Os dados da publicação não podem ser nulos.");
        }
        if (info.title() == null || info.title().isBlank()) {
            throw new IllegalArgumentException("O título da publicação é obrigatório.");
        }
        if (info.title().trim().length() > MAX_TITLE_LENGTH) {
            throw new IllegalArgumentException("O título deve ter no máximo " + MAX_TITLE_LENGTH + " caracteres.");
        }
        if (info.description() != null && info.description().trim().length() > MAX_DESCRIPTION_LENGTH) {
            throw new IllegalArgumentException("A descrição deve ter no máximo " + MAX_DESCRIPTION_LENGTH + " caracteres.");
        }
        if (info.photoUrl() != null && !info.photoUrl().isBlank()) {
            String url = info.photoUrl().trim();
            if (url.length() > MAX_PHOTO_URL_LENGTH) {
                throw new IllegalArgumentException("O link da foto é longo demais.");
            }
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                throw new IllegalArgumentException("O link da foto deve começar com http:// ou https://.");
            }
        }
    }

    private void validate(MessageInfo info) {
        if (info == null) {
            throw new IllegalArgumentException("Os dados da mensagem não podem ser nulos.");
        }
        if (info.recipientId() == null || info.recipientId().isBlank()) {
            throw new IllegalArgumentException("Informe o destinatário da mensagem.");
        }
        if (info.content() == null || info.content().isBlank()) {
            throw new IllegalArgumentException("A mensagem não pode estar vazia.");
        }
        if (info.content().trim().length() > MAX_MESSAGE_LENGTH) {
            throw new IllegalArgumentException("A mensagem deve ter no máximo " + MAX_MESSAGE_LENGTH + " caracteres.");
        }
    }

    private String normalize(String text) {
        if (text == null) return "";
        return Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .toLowerCase().trim();
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private void ensureUser(User user) {
        if (user == null) {
            throw new SecurityException("Usuário não autenticado.");
        }
    }
}
