package co.api.room;

import co.api.config.ApiPath;
import co.api.room.mapper.RoomRequestMapper;
import co.api.room.mapper.RoomMembershipResponseMapper;
import co.api.room.mapper.RoomResponseMapper;
import co.api.room.request.CreateRoomRequest;
import co.api.room.request.SendRoomInvitationRequest;
import co.api.room.response.RoomMembershipResponse;
import co.api.room.response.RoomResponse;
import co.model.authentication.AuthenticatedIdentity;
import co.model.room.Room;
import co.model.room.RoomMembership;
import co.usecase.room.GetAllRoomByCriteriaUseCase;
import co.usecase.room.CreateRoomUseCase;
import co.usecase.room.JoinRoomUseCase;
import co.usecase.room.LeaveRoomUseCase;
import co.usecase.room.SendRequestJoinUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = ApiPath.ROUTE_ROOM, version = ApiPath.V1)
public class RoomApiRest {

    private final CreateRoomUseCase createRoomUseCase;
    private final GetAllRoomByCriteriaUseCase getAllRoomByCriteriaUseCase;
    private final JoinRoomUseCase joinRoomUseCase;
    private final LeaveRoomUseCase leaveRoomUseCase;
    private final SendRequestJoinUseCase sendRequestJoinUseCase;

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


    @GetMapping
    public ResponseEntity<List<RoomResponse>> getAllRoomsByCriteria(
            @AuthenticationPrincipal AuthenticatedIdentity identity,
            @RequestParam UUID communityId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String status
    ) {
        return ResponseEntity.status(HttpStatus.OK).body(
                getAllRoomByCriteriaUseCase.execute(
                        identity.userId(),
                        communityId,
                        name,
                        status
                ).stream().map(RoomResponseMapper::toResponse).toList()
        );
    }

    @PostMapping("/{roomId}/memberships")
    public ResponseEntity<RoomMembershipResponse> joinRoom(
            @AuthenticationPrincipal AuthenticatedIdentity identity,
            @PathVariable UUID roomId
    ) {
        RoomMembership membership = joinRoomUseCase.execute(roomId, identity.userId());
        return ResponseEntity.status(HttpStatus.CREATED).body(RoomMembershipResponseMapper.toResponse(membership));
    }

    @PostMapping("/{roomId}/invitations")
    public ResponseEntity<RoomMembershipResponse> inviteToPrivateRoom(
            @AuthenticationPrincipal AuthenticatedIdentity identity,
            @PathVariable UUID roomId,
            @Valid @RequestBody SendRoomInvitationRequest request
    ) {
        RoomMembership invitation = sendRequestJoinUseCase.execute(
                roomId,
                request.userId(),
                identity.userId()
        );
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(RoomMembershipResponseMapper.toResponse(invitation));
    }

    @DeleteMapping("/{roomId}/memberships/me")
    public ResponseEntity<Void> leaveRoom(
            @AuthenticationPrincipal AuthenticatedIdentity identity,
            @PathVariable UUID roomId
    ) {
        leaveRoomUseCase.execute(roomId, identity.userId());
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
