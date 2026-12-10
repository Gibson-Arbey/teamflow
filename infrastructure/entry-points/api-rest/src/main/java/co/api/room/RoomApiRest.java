package co.api.room;

import co.api.config.ApiPath;
import co.api.room.mapper.RoomRequestMapper;
import co.api.room.mapper.RoomResponseMapper;
import co.api.room.request.CreateRoomRequest;
import co.api.room.response.RoomResponse;
import co.model.authentication.AuthenticatedIdentity;
import co.model.room.Room;
import co.usecase.room.CreateRoomUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = ApiPath.ROUTE_ROOM, version = ApiPath.V1)
public class RoomApiRest {

    private final CreateRoomUseCase createRoomUseCase;

    @PostMapping
    public ResponseEntity<RoomResponse> createRoom(
            @AuthenticationPrincipal AuthenticatedIdentity identity,
            @Valid @RequestBody CreateRoomRequest request
    ) {
        Room createdRoom = createRoomUseCase.execute(
                RoomRequestMapper.toCommand(request),
                identity.userId()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(RoomResponseMapper.toResponse(createdRoom));
    }
}
