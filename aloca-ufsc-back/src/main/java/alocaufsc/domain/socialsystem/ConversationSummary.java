package alocaufsc.domain.socialsystem;

import alocaufsc.domain.entities.User;
import alocaufsc.domain.eventsystem.Event;

/**
 * Visão de um chat: agrupamento das mensagens entre o organizador e um participante
 * para um dado evento. Não é entidade nem Aggregate; é calculada a partir das mensagens.
 */
public record ConversationSummary(Event event, User otherUser, boolean viewerIsOrganizer,
                                  Message lastMessage, long unreadCount) {}
