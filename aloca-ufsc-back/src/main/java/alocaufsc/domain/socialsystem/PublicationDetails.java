package alocaufsc.domain.socialsystem;

import alocaufsc.domain.eventsystem.EventDetails;

/**
 * Publicação vista por um usuário: junta a publicação, os detalhes do evento
 * e a situação do usuário em relação ao evento.
 *
 * @param registered      se o usuário que consulta está inscrito no evento
 * @param viewerIsOrganizer se o usuário que consulta é o organizador do evento
 */
public record PublicationDetails(Publication publication, EventDetails event, boolean registered,
                                 boolean viewerIsOrganizer, long registrationCount) {}
