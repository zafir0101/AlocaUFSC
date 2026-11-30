package alocaufsc.entrypoint;

import alocaufsc.domain.entities.User;
import alocaufsc.domain.mappers.MessageMapper;
import alocaufsc.domain.mappers.PublicationMapper;
import alocaufsc.domain.socialsystem.SocialService;
import alocaufsc.entrypoint.DTO.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/social")
@CrossOrigin(origins = "*")
public class SocialController {
    private final SocialService socialService;
    private final PublicationMapper publicationMapper;
    private final MessageMapper messageMapper;

    public SocialController(SocialService socialService, PublicationMapper publicationMapper,
                            MessageMapper messageMapper) {
        this.socialService = socialService;
        this.publicationMapper = publicationMapper;
        this.messageMapper = messageMapper;
    }

    // ---------------------------------------------------------------- Feed

    @GetMapping("/feed")
    public List<PublicationResponse> feed(@AuthenticationPrincipal User user,
                                          @RequestParam(required = false) String q) {
        return publicationMapper.toResponseList(socialService.getFeed(user, q));
    }

    @PostMapping("/publications")
    public ResponseEntity<PublicationResponse> createPublication(@AuthenticationPrincipal User user,
                                                                 @RequestBody PublicationRequest request) {
        var created = socialService.createPublication(user, publicationMapper.toInfo(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(publicationMapper.toResponse(created));
    }

    @GetMapping("/publications/eligible-events")
    public List<EventResponse> publishableEvents(@AuthenticationPrincipal User user) {
        return socialService.getPublishableEvents(user).stream().map(EventResponse::from).toList();
    }

    // ------------------------------------------------------------ Mensagens

    @GetMapping("/conversations")
    public List<ConversationResponse> conversations(@AuthenticationPrincipal User user) {
        return messageMapper.toConversationResponseList(socialService.getConversations(user), user);
    }

    @GetMapping("/conversations/{eventId}/{otherUserId}")
    public List<MessageResponse> conversation(@AuthenticationPrincipal User user,
                                              @PathVariable String eventId, @PathVariable String otherUserId) {
        return messageMapper.toResponseList(socialService.getConversation(user, eventId, otherUserId), user);
    }

    @PatchMapping("/conversations/{eventId}/{otherUserId}/read")
    public ResponseEntity<Void> markConversationAsRead(@AuthenticationPrincipal User user,
                                                       @PathVariable String eventId,
                                                       @PathVariable String otherUserId) {
        socialService.markConversationAsRead(user, eventId, otherUserId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/messages")
    public ResponseEntity<MessageResponse> sendMessage(@AuthenticationPrincipal User user,
                                                       @RequestBody MessageRequest request) {
        var sent = socialService.sendMessage(user, messageMapper.toInfo(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(messageMapper.toResponse(sent, user));
    }

    @PatchMapping("/messages/{id}/read")
    public MessageResponse markAsRead(@AuthenticationPrincipal User user, @PathVariable String id) {
        return messageMapper.toResponse(socialService.markAsRead(user, id), user);
    }

    @GetMapping("/messages/unread-count")
    public Map<String, Long> countUnread(@AuthenticationPrincipal User user) {
        return Map.of("naoLidas", socialService.countUnreadMessages(user));
    }
}
