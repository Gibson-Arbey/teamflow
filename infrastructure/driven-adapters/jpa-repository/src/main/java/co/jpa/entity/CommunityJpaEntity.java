package co.jpa.entity;

import co.model.community.CommunityVisibility;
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
@Table(name = "communities")
public class CommunityJpaEntity {

    @Id
    @Column(name = "comm_id", nullable = false, unique = true)
    private UUID id;

    @Column(name = "comm_name", nullable = false)
    private String name;

    @Column(name = "comm_description", nullable = false)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "comm_visibility", nullable = false)
    private CommunityVisibility visibility;

    @Column(name = "comm_createdat", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "comm_updatedat", nullable = false)
    private LocalDateTime updatedAt;
}
