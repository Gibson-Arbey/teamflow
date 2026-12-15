package co.api.sse;

import co.model.authentication.AuthenticatedIdentity;
import co.usecase.room.SubscribeToRoomEventsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/rooms", version = "1")
public class RoomEventsSse {

    private final SubscribeToRoomEventsUseCase subscribeToRoomEventsUseCase;
    private final RoomSseEmitterRegistry emitterRegistry;

    @GetMapping(path = "/{roomId}/events", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribe(
            @AuthenticationPrincipal AuthenticatedIdentity identity,
            @PathVariable UUID roomId
    ) throws IOException {
        subscribeToRoomEventsUseCase.execute(roomId, identity.userId());
        return emitterRegistry.subscribe(roomId);
    }
}
