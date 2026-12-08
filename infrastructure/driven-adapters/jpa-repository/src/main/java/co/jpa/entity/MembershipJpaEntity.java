package co.jpa.entity;

import co.model.membership.CommunityRole;
import co.model.membership.MembershipStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "memberships")
public class MembershipJpaEntity {

    @Id
    @Column(name = "memb_id", nullable = false, unique = true)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "comm_id", nullable = false)
    private UUID communityId;

    @Enumerated(EnumType.STRING)
    @Column(name = "memb_role", nullable = false)
    private CommunityRole role;

    @Enumerated(EnumType.STRING)
    @Column(name = "memb_status", nullable = false)
    private MembershipStatus status;

    @Column(name = "memb_joinedat", nullable = false)
    private LocalDateTime joinedAt;
}
