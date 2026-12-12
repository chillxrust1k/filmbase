package io.github.chillxrust1k.filmbase.web;

import io.github.chillxrust1k.filmbase.service.CollectionService;
import io.github.chillxrust1k.filmbase.service.CurrentUser;
import io.github.chillxrust1k.filmbase.service.FriendService;
import io.github.chillxrust1k.filmbase.web.dto.Dtos.CollectionEntryDto;
import io.github.chillxrust1k.filmbase.web.dto.Dtos.UserSummary;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class FriendController {

    private final CurrentUser currentUser;
    private final FriendService friendService;
    private final CollectionService collectionService;

    public FriendController(CurrentUser currentUser, FriendService friendService, CollectionService collectionService) {
        this.currentUser = currentUser;
        this.friendService = friendService;
        this.collectionService = collectionService;
    }

    @GetMapping("/friends")
    public List<UserSummary> friends(@RequestParam(defaultValue = "") String q) {
        return friendService.friends(currentUser.id(), q).stream().map(UserSummary::of).toList();
    }

    @PostMapping("/friends/{userId}")
    @ResponseStatus(HttpStatus.CREATED)
    public UserSummary addFriend(@PathVariable Long userId) {
        return UserSummary.of(friendService.add(currentUser.get(), userId));
    }

    @DeleteMapping("/friends/{userId}")
    public ResponseEntity<Void> removeFriend(@PathVariable Long userId) {
        friendService.remove(currentUser.id(), userId);
        return ResponseEntity.noContent().build();
    }

    /** Кого можно добавить в друзья. */
    @GetMapping("/users/candidates")
    public List<UserSummary> candidates(@RequestParam(defaultValue = "") String q) {
        return friendService.candidates(currentUser.id(), q).stream().map(UserSummary::of).toList();
    }

    @GetMapping("/users/{userId}/films")
    public List<CollectionEntryDto> userFilms(@PathVariable Long userId, @RequestParam(defaultValue = "") String q) {
        return collectionService.userCollection(currentUser.id(), userId, q).stream()
                .map(CollectionEntryDto::of).toList();
    }
}
