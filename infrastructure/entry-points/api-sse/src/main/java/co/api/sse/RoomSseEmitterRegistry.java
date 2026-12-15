package co.api.sse;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class RoomSseEmitterRegistry {

    private static final long CONNECTION_TIMEOUT_MILLIS = Duration.ofMinutes(30).toMillis();

    private final ConcurrentMap<UUID, ConcurrentMap<UUID, SseEmitter>> emittersByRoom =
            new ConcurrentHashMap<>();

    public SseEmitter subscribe(UUID roomId) throws IOException {
        UUID subscriptionId = UUID.randomUUID();
        SseEmitter emitter = new SseEmitter(CONNECTION_TIMEOUT_MILLIS);
        emittersByRoom.computeIfAbsent(roomId, ignored -> new ConcurrentHashMap<>())
                .put(subscriptionId, emitter);

        Runnable removeSubscription = () -> remove(roomId, subscriptionId);
        emitter.onCompletion(removeSubscription);
        emitter.onTimeout(() -> {
            removeSubscription.run();
            emitter.complete();
        });
        emitter.onError(ignored -> removeSubscription.run());

        try {
            emitter.send(SseEmitter.event()
                    .name("subscribed")
                    .id(subscriptionId.toString())
                    .data(roomId));
        } catch (IOException exception) {
            removeSubscription.run();
            emitter.completeWithError(exception);
            throw exception;
        }

        return emitter;
    }

    private void remove(UUID roomId, UUID subscriptionId) {
        emittersByRoom.computeIfPresent(roomId, (ignored, roomEmitters) -> {
            roomEmitters.remove(subscriptionId);
            return roomEmitters.isEmpty() ? null : roomEmitters;
        });
    }
}
