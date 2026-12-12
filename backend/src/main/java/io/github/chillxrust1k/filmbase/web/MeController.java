package io.github.chillxrust1k.filmbase.web;

import io.github.chillxrust1k.filmbase.service.CollectionService;
import io.github.chillxrust1k.filmbase.service.CurrentUser;
import io.github.chillxrust1k.filmbase.service.UserService;
import io.github.chillxrust1k.filmbase.web.dto.Dtos.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Всё, что относится к текущему пользователю: коллекция, настройки, пароль. */
@RestController
@RequestMapping("/api/me")
public class MeController {

    private final CurrentUser currentUser;
    private final CollectionService collectionService;
    private final UserService userService;

    public MeController(CurrentUser currentUser, CollectionService collectionService, UserService userService) {
        this.currentUser = currentUser;
        this.collectionService = collectionService;
        this.userService = userService;
    }

    @GetMapping("/films")
    public List<CollectionEntryDto> myFilms(@RequestParam(defaultValue = "") String q) {
        return collectionService.myCollection(currentUser.id(), q).stream().map(CollectionEntryDto::of).toList();
    }

    @PostMapping("/films/{filmId}")
    @ResponseStatus(HttpStatus.CREATED)
    public CollectionEntryDto addFilm(@PathVariable Long filmId) {
        return CollectionEntryDto.of(collectionService.add(currentUser.get(), filmId));
    }

    @PatchMapping("/films/entries/{entryId}")
    public CollectionEntryDto updateEntry(@PathVariable Long entryId, @Valid @RequestBody CollectionUpdateRequest req) {
        return CollectionEntryDto.of(collectionService.update(currentUser.id(), entryId, req));
    }

    @DeleteMapping("/films/entries/{entryId}")
    public ResponseEntity<Void> removeEntry(@PathVariable Long entryId) {
        collectionService.remove(currentUser.id(), entryId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/settings")
    public UserDto updateSettings(@RequestBody SettingsRequest req) {
        return UserDto.of(userService.updateSettings(currentUser.get(), req));
    }

    @PostMapping("/password")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody PasswordChangeRequest req) {
        userService.changePassword(currentUser.get(), req);
        return ResponseEntity.noContent().build();
    }
}
