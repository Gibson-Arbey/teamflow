package co.jpa.entity;

import co.model.membership.CommunityRole;
import co.model.membership.MembershipStatus;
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
@Table(name = "memberships")
public class MembershipJpaEntity {

    @Id
    @Column(name = "memb_id", nullable = false, unique = true)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private UserJpaEntity user;

    @ManyToOne
    @JoinColumn(name = "comm_id", nullable = false)
    private CommunityJpaEntity community;

    @Enumerated(EnumType.STRING)
    @Column(name = "memb_role", nullable = false)
    private CommunityRole role;

    @Enumerated(EnumType.STRING)
    @Column(name = "memb_status", nullable = false)
    private MembershipStatus status;

    @Column(name = "memb_joinedat", nullable = false)
    private LocalDateTime joinedAt;
}
