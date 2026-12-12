package io.github.chillxrust1k.filmbase.web;

import io.github.chillxrust1k.filmbase.service.CollectionService;
import io.github.chillxrust1k.filmbase.service.FilmService;
import io.github.chillxrust1k.filmbase.web.dto.Dtos.FilmDto;
import io.github.chillxrust1k.filmbase.web.dto.Dtos.FilmRequest;
import io.github.chillxrust1k.filmbase.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/films")
public class FilmController {

    private final FilmService filmService;
    private final CollectionService collectionService;
    private final UserRepository users;

    public FilmController(FilmService filmService, CollectionService collectionService, UserRepository users) {
        this.filmService = filmService;
        this.collectionService = collectionService;
        this.users = users;
    }

    /** Каталог: поиск по названию, жанру или режиссёру. Доступен без входа. */
    @GetMapping
    public List<FilmDto> list(@RequestParam(defaultValue = "") String q, Authentication auth) {
        Set<Long> mine = (auth == null || auth instanceof AnonymousAuthenticationToken)
                ? Set.of()
                : users.findByLogin(auth.getName()).map(u -> collectionService.myFilmIds(u.getId())).orElse(Set.of());
        return filmService.search(q).stream().map(f -> FilmDto.of(f, mine.contains(f.getId()))).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FilmDto create(@Valid @RequestBody FilmRequest req) {
        return FilmDto.of(filmService.create(req), false);
    }

    @PutMapping("/{id}")
    public FilmDto update(@PathVariable Long id, @Valid @RequestBody FilmRequest req) {
        return FilmDto.of(filmService.update(id, req), false);
    }
}
