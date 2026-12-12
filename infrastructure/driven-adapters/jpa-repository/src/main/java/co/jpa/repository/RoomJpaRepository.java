package co.jpa.repository;

import co.jpa.entity.RoomJpaEntity;
import co.model.room.RoomStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface RoomJpaRepository extends JpaRepository<RoomJpaEntity, UUID> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update RoomJpaEntity r set r.status = :status where r.id = :id")
    int updateStatusById(@Param("id") UUID id, @Param("status") RoomStatus status);

    @Query("""
        select r from RoomJpaEntity r
        where (:communityId is null or r.community.id = :communityId)
        and (:name = '' or lower(r.name) like lower(concat('%', :name, '%')))
        and r.type = co.model.room.RoomType.PUBLIC
        and (:status is null or r.status = :status)
    """)
    List<RoomJpaEntity> findAllByCriteria(
            @Param("communityId") UUID communityId,
            @Param("name") String name,
            @Param("status") RoomStatus status
    );
}
