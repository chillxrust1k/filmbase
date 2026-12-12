package io.github.chillxrust1k.filmbase.repository;

import io.github.chillxrust1k.filmbase.domain.Friendship;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FriendshipRepository extends JpaRepository<Friendship, Long> {

    @Query("""
            select f from Friendship f
            where f.owner.id = :ownerId
              and lower(f.friend.login) like lower(concat('%', :q, '%'))
            order by f.friend.login
            """)
    List<Friendship> findByOwner(@Param("ownerId") Long ownerId, @Param("q") String q);

    Optional<Friendship> findByOwnerIdAndFriendId(Long ownerId, Long friendId);

    boolean existsByOwnerIdAndFriendId(Long ownerId, Long friendId);
}
