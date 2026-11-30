package alocaufsc.domain.mappers;

import alocaufsc.domain.eventsystem.Registration;
import alocaufsc.domain.eventsystem.RegistrationDetails;
import alocaufsc.entrypoint.DTO.EventResponse;
import alocaufsc.entrypoint.DTO.RegistrationResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RegistrationMapper {

    public RegistrationResponse toResponse(RegistrationDetails d) {
        Registration r = d.registration();
        return new RegistrationResponse(
                r.getId(), r.getEventRef().getId(), r.getRegisteredAt(),
                d.event().creator().getId(),
                EventResponse.from(d.event()));
    }

    public List<RegistrationResponse> toResponseList(List<RegistrationDetails> registrations) {
        return registrations.stream().map(this::toResponse).toList();
    }
}
