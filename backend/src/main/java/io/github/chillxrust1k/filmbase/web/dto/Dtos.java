package io.github.chillxrust1k.filmbase.web.dto;

import io.github.chillxrust1k.filmbase.domain.CollectionEntry;
import io.github.chillxrust1k.filmbase.domain.Film;
import io.github.chillxrust1k.filmbase.domain.Role;
import io.github.chillxrust1k.filmbase.domain.User;
import io.github.chillxrust1k.filmbase.domain.WatchStatus;
import jakarta.validation.constraints.*;

/** Все DTO API в одном месте: запросы и ответы. Сущности наружу не отдаются. */
public final class Dtos {

    private Dtos() {
    }

    // ---------- запросы ----------

    public record RegisterRequest(
            @NotBlank @Size(min = 3, max = 50) @Pattern(regexp = "[A-Za-z0-9_.-]+", message = "латиница, цифры, _ . -") String login,
            @NotBlank @Email @Size(max = 120) String email,
            @NotBlank @Size(min = 6, max = 100) String password) {
    }

    public record LoginRequest(@NotBlank String login, @NotBlank String password) {
    }

    public record FilmRequest(
            @NotBlank @Size(max = 200) String title,
            @Size(max = 120) String director,
            @Size(max = 80) String genre,
            @Size(max = 2000) String description,
            @Min(1888) @Max(2100) int year,
            @Size(max = 500) String posterUrl) {
    }

    public record CollectionUpdateRequest(
            @NotNull WatchStatus status,
            @Min(1) @Max(10) Integer rating) {
    }

    public record SettingsRequest(boolean allowFriendRequests, boolean collectionPublic) {
    }

    public record PasswordChangeRequest(
            @NotBlank String oldPassword,
            @NotBlank @Size(min = 6, max = 100) String newPassword) {
    }

    // ---------- ответы ----------

    public record UserDto(Long id, String login, String email, Role role,
                          boolean allowFriendRequests, boolean collectionPublic) {
        public static UserDto of(User u) {
            return new UserDto(u.getId(), u.getLogin(), u.getEmail(), u.getRole(),
                    u.isAllowFriendRequests(), u.isCollectionPublic());
        }
    }

    /** Публичная карточка пользователя: без email и настроек. */
    public record UserSummary(Long id, String login, boolean collectionPublic) {
        public static UserSummary of(User u) {
            return new UserSummary(u.getId(), u.getLogin(), u.isCollectionPublic());
        }
    }

    public record FilmDto(Long id, String title, String director, String genre, String description,
                          int year, String posterUrl, double rating, int ratingCount, boolean inMyCollection) {
        public static FilmDto of(Film f, boolean inMyCollection) {
            return new FilmDto(f.getId(), f.getTitle(), f.getDirector(), f.getGenre(), f.getDescription(),
                    f.getYear(), f.getPosterUrl(), Math.round(f.getRating() * 10) / 10.0, f.getRatingCount(),
                    inMyCollection);
        }
    }

    public record CollectionEntryDto(Long id, FilmDto film, WatchStatus status, Integer rating) {
        public static CollectionEntryDto of(CollectionEntry e) {
            return new CollectionEntryDto(e.getId(), FilmDto.of(e.getFilm(), true), e.getStatus(), e.getRating());
        }
    }

    public record ErrorDto(String message) {
    }
}
