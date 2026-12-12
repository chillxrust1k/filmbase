package io.github.chillxrust1k.filmbase.repository;

import io.github.chillxrust1k.filmbase.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByLogin(String login);

    boolean existsByLoginIgnoreCase(String login);

    boolean existsByEmailIgnoreCase(String email);

    /** Пользователи, которых можно добавить в друзья: разрешили это, не я сам и ещё не в друзьях. */
    @Query("""
            select u from User u
            where u.allowFriendRequests = true
              and u.id <> :meId
              and lower(u.login) like lower(concat('%', :q, '%'))
              and u.id not in (select f.friend.id from Friendship f where f.owner.id = :meId)
            order by u.login
            """)
    List<User> findCandidates(@Param("meId") Long meId, @Param("q") String q);
}
