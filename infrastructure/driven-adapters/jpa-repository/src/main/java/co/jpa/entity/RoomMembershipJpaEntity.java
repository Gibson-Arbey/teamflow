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
                name = "uk_room_memberships_room_user",
                columnNames = {"room_id", "user_id"}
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
    @JoinColumn(name = "user_id", nullable = false)
    private UserJpaEntity user;

    @Enumerated(EnumType.STRING)
    @Column(name = "rmemb_status", nullable = false)
    private RoomMembershipStatus status;

    @Column(name = "rmemb_joinedat", nullable = false)
    private LocalDateTime joinedAt;

    @Column(name = "rmemb_leftat")
    private LocalDateTime leftAt;
}
