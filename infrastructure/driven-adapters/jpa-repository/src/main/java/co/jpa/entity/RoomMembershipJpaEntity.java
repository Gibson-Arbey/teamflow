package co.jpa.entity;

import co.model.room.RoomMembershipStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(
        name = "room_memberships",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_room_memberships_room_membership",
                columnNames = {"room_id", "memb_id"}
        )
)
public class RoomMembershipJpaEntity {

    @Id
    @Column(name = "rmemb_id", nullable = false, unique = true)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    private RoomJpaEntity room;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "memb_id", nullable = false)
    private MembershipJpaEntity membership;

    @Enumerated(EnumType.STRING)
    @Column(name = "rmemb_status", nullable = false)
    private RoomMembershipStatus status;

    @Column(name = "rmemb_createdat", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "rmemb_joinedat")
    private LocalDateTime joinedAt;

    @Column(name = "rmemb_leftat")
    private LocalDateTime leftAt;
}
