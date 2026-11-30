package alocaufsc.technicalservices.persistence;

import alocaufsc.domain.allocationsystem.Allocation;
import alocaufsc.domain.allocationsystem.AllocationStatus;
import alocaufsc.domain.allocationsystem.Venue;
import alocaufsc.domain.entities.User;
import alocaufsc.domain.eventsystem.Event;
import alocaufsc.domain.eventsystem.EventStatus;
import alocaufsc.domain.eventsystem.Registration;
import alocaufsc.domain.notificationsystem.Notification;
import alocaufsc.domain.socialsystem.Message;
import alocaufsc.domain.socialsystem.Publication;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.StreamSupport;

@Component
public class FacadeDbRest {
    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final AllocationRepository allocationRepository;
    private final VenueRepository venueRepository;
    private final NotificationRepository notificationRepository;
    private final PublicationRepository publicationRepository;
    private final RegistrationRepository registrationRepository;
    private final MessageRepository messageRepository;

    /** Chave simétrica do pgcrypto para o conteúdo das mensagens (ver application.properties). */
    private final String messageEncryptionKey;

    public FacadeDbRest(UserRepository u, EventRepository e, AllocationRepository a,
                        NotificationRepository n, VenueRepository v,
                        PublicationRepository p, RegistrationRepository r, MessageRepository m,
                        @Value("${aloca.security.message-encryption-key}") String messageEncryptionKey) {
        this.userRepository = u;
        this.eventRepository = e;
        this.allocationRepository = a;
        this.venueRepository = v;
        this.notificationRepository = n;
        this.publicationRepository = p;
        this.registrationRepository = r;
        this.messageRepository = m;
        if (messageEncryptionKey == null || messageEncryptionKey.isBlank()) {
            throw new IllegalStateException("Defina a propriedade aloca.security.message-encryption-key.");
        }
        this.messageEncryptionKey = messageEncryptionKey;
    }

    public User saveUser(User user) {
        userRepository.save(user);
        return user;
    }

    public Optional<User> findUserById(String userId) {
        return userRepository.findById(userId);
    }

    public Optional<User> findUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public List<User> findAllUsers() {
        return StreamSupport.stream(userRepository.findAll().spliterator(), false).toList();

    }
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    public Venue saveVenue(Venue venue) {
        venueRepository.save(venue);
        return venue;
    }

    public Optional<Venue> findVenueById (String venueId) {
        return venueRepository.findById(venueId);

    }
    public List<Venue> findAvailableVenues(LocalDateTime start, LocalDateTime end) {
        return venueRepository.findAvailableVenues(start, end);
    }

    public boolean hasConflict(String venueId, LocalDateTime start, LocalDateTime end) {
        return (venueRepository.hasConflict(venueId, start, end) != 0);
    }
    public List<Venue> findAllVenues() {
        return StreamSupport.stream(venueRepository.findAll().spliterator(), false).toList();
    }

    public void deleteVenueById(String venueId) {
        venueRepository.deleteById(venueId);
    }

    public Event saveEvent(Event event) {
        eventRepository.save(event);
        return event;
    }

    public Optional<Event> findEventById(String eventId) {
        return eventRepository.findById(eventId);
    }

    public Optional<Event> findEventByAllocationId(String allocationId) {
        return eventRepository.findByAllocationRef(allocationId);
    }

    public List<Event> findEventsByStatus(EventStatus status) {
        return StreamSupport.stream(eventRepository.findByStatus(status).spliterator(), false).toList();
    }
    public List<Event> findAllEvents() {
        return StreamSupport.stream(eventRepository.findAll().spliterator(), false).toList();
    }

    public List<Event> findEventsByCreator(String creatorId) {
        return eventRepository.findByCreatorRef(creatorId);
    }

    public Notification saveNotification(Notification notification) {
        notificationRepository.save(notification);
        return notification;
    }

    public Optional<Notification> findNotificationById(String notificationId) {
        return notificationRepository.findById(notificationId);
    }

    public List<Notification> findNotificationsByRecipient(String recipientId) {
        return notificationRepository.findByRecipientRef(recipientId);
    }

    public void deleteNotification(String notificationId) {
        notificationRepository.deleteById(notificationId);
    }


    public Allocation saveAllocation(Allocation allocation) {
        allocationRepository.save(allocation);
        return allocation;
    }

    public Optional<Allocation> findAllocationById(String allocationId) {
        return allocationRepository.findById(allocationId);
    }

    public List<Allocation> findAllocationsByStatus(AllocationStatus status) {
        return allocationRepository.findByStatus(status);
    }

    public List<Allocation> findAllocationsByRequester(String requesterId) {
        return allocationRepository.findByRequesterRef(requesterId);
    }

    public Publication savePublication(Publication publication) {
        publicationRepository.save(publication);
        return publication;
    }

    public Optional<Publication> findPublicationByEventId(String eventId) {
        return publicationRepository.findByEventRef(eventId);
    }

    public List<Publication> findAllPublications() {
        return StreamSupport.stream(publicationRepository.findAll().spliterator(), false).toList();
    }

    public Registration saveRegistration(Registration registration) {
        registrationRepository.save(registration);
        return registration;
    }

    public Optional<Registration> findRegistration(String eventId, String userId) {
        return registrationRepository.findByEventRefAndUserRef(eventId, userId);
    }

    public List<Registration> findRegistrationsByUser(String userId) {
        return registrationRepository.findByUserRef(userId);
    }

    public long countRegistrationsByEvent(String eventId) {
        return registrationRepository.countByEventRef(eventId);
    }

    public void deleteRegistration(String registrationId) {
        registrationRepository.deleteById(registrationId);
    }

    /**
     * Mensagens novas são inseridas cifradas; nas existentes, só a confirmação de leitura
     * pode mudar (o conteúdo é imutável).
     */
    public Message saveMessage(Message message) {
        if (message.isNew()) {
            messageRepository.insertEncrypted(message.getId(), message.getEventRef().getId(),
                    message.getSenderRef().getId(), message.getRecipientRef().getId(), message.getContent(),
                    message.getSentAt(), message.isRead(), messageEncryptionKey);
            message.markAsOld();
        } else {
            messageRepository.updateReadStatus(message.getId(), message.isRead());
        }
        return message;
    }

    public Optional<Message> findMessageById(String messageId) {
        return messageRepository.findDecryptedById(messageId, messageEncryptionKey);
    }

    public List<Message> findMessagesByParticipant(String userId) {
        return messageRepository.findDecryptedByParticipant(userId, messageEncryptionKey);
    }

    public List<Message> findConversation(String eventId, String userId, String otherUserId) {
        return messageRepository.findDecryptedConversation(eventId, userId, otherUserId, messageEncryptionKey);
    }

    public long countUnreadMessages(String userId) {
        return messageRepository.countUnreadByRecipient(userId);
    }
}