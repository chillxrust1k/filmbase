package io.github.chillxrust1k.filmbase.repository;

import io.github.chillxrust1k.filmbase.domain.Film;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FilmRepository extends JpaRepository<Film, Long> {

    @Query("""
            select f from Film f
            where lower(f.title) like lower(concat('%', :q, '%'))
               or lower(f.genre) like lower(concat('%', :q, '%'))
               or lower(f.director) like lower(concat('%', :q, '%'))
            order by f.title
            """)
    List<Film> search(@Param("q") String q);

    boolean existsByTitleIgnoreCaseAndYear(String title, int year);

    boolean existsByTitleIgnoreCaseAndYearAndIdNot(String title, int year, Long id);
}
