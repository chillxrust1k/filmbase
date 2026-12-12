package io.github.chillxrust1k.filmbase.service;

import io.github.chillxrust1k.filmbase.domain.Film;
import io.github.chillxrust1k.filmbase.repository.FilmRepository;
import io.github.chillxrust1k.filmbase.web.dto.Dtos.FilmRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FilmService {

    private final FilmRepository films;

    public FilmService(FilmRepository films) {
        this.films = films;
    }

    @Transactional(readOnly = true)
    public List<Film> search(String q) {
        return films.search(q == null ? "" : q.trim());
    }

    @Transactional
    public Film create(FilmRequest req) {
        if (films.existsByTitleIgnoreCaseAndYear(req.title().trim(), req.year())) {
            throw ApiException.conflict("Этот фильм уже есть в каталоге");
        }
        return films.save(new Film(req.title().trim(), req.director(), req.genre(),
                req.description(), req.year(), req.posterUrl()));
    }

    @Transactional
    public Film update(Long id, FilmRequest req) {
        Film film = films.findById(id).orElseThrow(() -> ApiException.notFound("Фильм не найден"));
        if (films.existsByTitleIgnoreCaseAndYearAndIdNot(req.title().trim(), req.year(), id)) {
            throw ApiException.conflict("Фильм с таким названием и годом уже есть");
        }
        film.update(req.title().trim(), req.director(), req.genre(), req.description(), req.year(), req.posterUrl());
        return film;
    }
}
