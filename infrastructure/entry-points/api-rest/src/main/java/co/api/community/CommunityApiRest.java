package co.api.community;

import co.api.community.mapper.CommunityRequestMapper;
import co.api.community.mapper.CommunityResponseMapper;
import co.api.community.mapper.CommunityMemberResponseMapper;
import co.api.community.mapper.MembershipResponseMapper;
import co.api.community.request.AssignCommunityRoleRequest;
import co.api.community.request.CreateCommunityRequest;
import co.api.community.request.ModerateCommunityMemberRequest;
import co.api.community.request.UpdateCommunityRequest;
import co.api.community.request.TransferCommunityOwnershipRequest;
import co.api.community.response.CommunityResponse;
import co.api.community.response.CommunityMemberResponse;
import co.api.community.response.MembershipResponse;
import co.api.config.ApiPath;
import co.model.authentication.AuthenticatedIdentity;
import co.model.community.Community;
import co.model.membership.Membership;
import co.usecase.community.AssignCommunityRoleUseCase;
import co.usecase.community.CreateCommunityUseCase;
import co.usecase.community.GetCommunityMembersUseCase;
import co.usecase.community.GetPendingMembershipRequestsUseCase;
import co.usecase.community.GetPublicCommunitiesUseCase;
import co.usecase.community.JoinCommunityUseCase;
import co.usecase.community.LeaveCommunityUseCase;
import co.usecase.community.ModerateCommunityMemberUseCase;
import co.usecase.community.ReviewMembershipRequestUseCase;
import co.usecase.community.UpdateCommunityUseCase;
import co.usecase.community.TransferCommunityOwnershipUseCase;
import co.usecase.community.command.CreateCommunityCommand;
import co.usecase.community.command.UpdateCommunityCommand;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = ApiPath.ROUTE_COMMUNITY, version = ApiPath.V1)
public class CommunityApiRest {

    private final CreateCommunityUseCase createCommunityUseCase;
    private final GetPublicCommunitiesUseCase getPublicCommunitiesUseCase;
    private final UpdateCommunityUseCase updateCommunityUseCase;
    private final JoinCommunityUseCase joinCommunityUseCase;
    private final ModerateCommunityMemberUseCase moderateCommunityMemberUseCase;
    private final GetCommunityMembersUseCase getCommunityMembersUseCase;
    private final GetPendingMembershipRequestsUseCase getPendingMembershipRequestsUseCase;
    private final ReviewMembershipRequestUseCase reviewMembershipRequestUseCase;
    private final AssignCommunityRoleUseCase assignCommunityRoleUseCase;
    private final LeaveCommunityUseCase leaveCommunityUseCase;
    private final TransferCommunityOwnershipUseCase transferCommunityOwnershipUseCase;

    @PostMapping
    public ResponseEntity<CommunityResponse> createCommunity(
            @AuthenticationPrincipal AuthenticatedIdentity identity,
            @Valid @RequestBody CreateCommunityRequest request
    ) {
        CreateCommunityCommand command = CommunityRequestMapper.toCreateCommand(request);
        Community community = createCommunityUseCase.execute(identity.userId(), command);
        return ResponseEntity.status(HttpStatus.CREATED).body(CommunityResponseMapper.toResponse(community));
    }

    @GetMapping("/public")
    public ResponseEntity<List<CommunityResponse>> getPublicCommunities() {
        List<CommunityResponse> response = getPublicCommunitiesUseCase.execute().stream()
                .map(CommunityResponseMapper::toResponse)
                .toList();
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{communityId}")
    public ResponseEntity<CommunityResponse> updateCommunity(
            @AuthenticationPrincipal AuthenticatedIdentity identity,
            @PathVariable UUID communityId,
            @Valid @RequestBody UpdateCommunityRequest request
    ) {
        UpdateCommunityCommand command = CommunityRequestMapper.toUpdateCommand(request);
        Community community = updateCommunityUseCase.execute(identity.userId(), communityId, command);
        return ResponseEntity.ok(CommunityResponseMapper.toResponse(community));
    }

    @PostMapping("/{communityId}/memberships")
    public ResponseEntity<MembershipResponse> joinOrRequestAccess(
            @AuthenticationPrincipal AuthenticatedIdentity identity,
            @PathVariable UUID communityId
    ) {
        Membership membership = joinCommunityUseCase.execute(identity.userId(), communityId);
        return ResponseEntity.status(HttpStatus.CREATED).body(MembershipResponseMapper.toResponse(membership));
    }

    @PatchMapping("/{communityId}/members/{memberUserId}/status")
    public ResponseEntity<MembershipResponse> moderateMember(
            @AuthenticationPrincipal AuthenticatedIdentity identity,
            @PathVariable UUID communityId,
            @PathVariable UUID memberUserId,
            @Valid @RequestBody ModerateCommunityMemberRequest request
    ) {
        Membership membership = moderateCommunityMemberUseCase.execute(
                identity.userId(),
                communityId,
                memberUserId,
                request.status()
        );
        return ResponseEntity.ok(MembershipResponseMapper.toResponse(membership));
    }

    @GetMapping("/{communityId}/members")
    public ResponseEntity<List<CommunityMemberResponse>> getMembers(
            @AuthenticationPrincipal AuthenticatedIdentity identity,
            @PathVariable UUID communityId
    ) {
        List<CommunityMemberResponse> response = getCommunityMembersUseCase.execute(identity.userId(), communityId)
                .stream()
                .map(CommunityMemberResponseMapper::toResponse)
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{communityId}/membership-requests")
    public ResponseEntity<List<MembershipResponse>> getPendingMembershipRequests(
            @AuthenticationPrincipal AuthenticatedIdentity identity,
            @PathVariable UUID communityId
    ) {
        List<MembershipResponse> response = getPendingMembershipRequestsUseCase
                .execute(identity.userId(), communityId)
                .stream()
                .map(MembershipResponseMapper::toResponse)
                .toList();
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{communityId}/membership-requests/{requesterUserId}/approve")
    public ResponseEntity<MembershipResponse> approveMembershipRequest(
            @AuthenticationPrincipal AuthenticatedIdentity identity,
            @PathVariable UUID communityId,
            @PathVariable UUID requesterUserId
    ) {
        Membership membership = reviewMembershipRequestUseCase.approve(
                identity.userId(), communityId, requesterUserId
        );
        return ResponseEntity.ok(MembershipResponseMapper.toResponse(membership));
    }

    @DeleteMapping("/{communityId}/membership-requests/{requesterUserId}")
    public ResponseEntity<Void> rejectMembershipRequest(
            @AuthenticationPrincipal AuthenticatedIdentity identity,
            @PathVariable UUID communityId,
            @PathVariable UUID requesterUserId
    ) {
        reviewMembershipRequestUseCase.reject(identity.userId(), communityId, requesterUserId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{communityId}/members/{memberUserId}/role")
    public ResponseEntity<MembershipResponse> assignRole(
            @AuthenticationPrincipal AuthenticatedIdentity identity,
            @PathVariable UUID communityId,
            @PathVariable UUID memberUserId,
            @Valid @RequestBody AssignCommunityRoleRequest request
    ) {
        Membership membership = assignCommunityRoleUseCase.execute(
                identity.userId(), communityId, memberUserId, request.role()
        );
        return ResponseEntity.ok(MembershipResponseMapper.toResponse(membership));
    }

    @DeleteMapping("/{communityId}/memberships/me")
    public ResponseEntity<Void> leaveCommunity(
            @AuthenticationPrincipal AuthenticatedIdentity identity,
            @PathVariable UUID communityId
    ) {
        leaveCommunityUseCase.execute(identity.userId(), communityId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{communityId}/owner")
    public ResponseEntity<MembershipResponse> transferOwnership(
            @AuthenticationPrincipal AuthenticatedIdentity identity,
            @PathVariable UUID communityId,
            @Valid @RequestBody TransferCommunityOwnershipRequest request
    ) {
        Membership newOwner = transferCommunityOwnershipUseCase.execute(
                identity.userId(), communityId, request.userId()
        );
        return ResponseEntity.ok(MembershipResponseMapper.toResponse(newOwner));
    }
}
