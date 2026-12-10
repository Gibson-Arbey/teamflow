package co.jpa.entity;

import co.model.room.RoomStatus;
import co.model.room.RoomType;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "rooms")
public class RoomJpaEntity {

    @Id
    @Column(name = "room_id", nullable = false, unique = true)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "comm_id")
    private CommunityJpaEntity community;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private UserJpaEntity user;

    @Column(name = "room_name")
    private String name;

    @Column(name = "room_description")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "room_type")
    private RoomType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "room_status")
    private RoomStatus status;
}
