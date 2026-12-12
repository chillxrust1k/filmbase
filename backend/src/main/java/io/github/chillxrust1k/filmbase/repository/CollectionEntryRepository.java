package io.github.chillxrust1k.filmbase.repository;

import io.github.chillxrust1k.filmbase.domain.CollectionEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CollectionEntryRepository extends JpaRepository<CollectionEntry, Long> {

    @Query("""
            select e from CollectionEntry e
            where e.user.id = :userId
              and lower(e.film.title) like lower(concat('%', :q, '%'))
            order by e.addedAt desc
            """)
    List<CollectionEntry> findByUser(@Param("userId") Long userId, @Param("q") String q);

    Optional<CollectionEntry> findByIdAndUserId(Long id, Long userId);

    boolean existsByUserIdAndFilmId(Long userId, Long filmId);

    @Query("select e.film.id from CollectionEntry e where e.user.id = :userId")
    List<Long> findFilmIdsByUser(@Param("userId") Long userId);

    @Query("select avg(e.rating), count(e.rating) from CollectionEntry e where e.film.id = :filmId and e.rating is not null")
    List<Object[]> ratingStats(@Param("filmId") Long filmId);
}
