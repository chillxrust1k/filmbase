package io.github.chillxrust1k.filmbase.service;

import io.github.chillxrust1k.filmbase.domain.CollectionEntry;
import io.github.chillxrust1k.filmbase.domain.Film;
import io.github.chillxrust1k.filmbase.domain.User;
import io.github.chillxrust1k.filmbase.repository.CollectionEntryRepository;
import io.github.chillxrust1k.filmbase.repository.FilmRepository;
import io.github.chillxrust1k.filmbase.repository.FriendshipRepository;
import io.github.chillxrust1k.filmbase.repository.UserRepository;
import io.github.chillxrust1k.filmbase.web.dto.Dtos.CollectionUpdateRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class CollectionService {

    private final CollectionEntryRepository entries;
    private final FilmRepository films;
    private final UserRepository users;
    private final FriendshipRepository friendships;

    public CollectionService(CollectionEntryRepository entries, FilmRepository films,
                             UserRepository users, FriendshipRepository friendships) {
        this.entries = entries;
        this.films = films;
        this.users = users;
        this.friendships = friendships;
    }

    @Transactional(readOnly = true)
    public List<CollectionEntry> myCollection(Long meId, String q) {
        return entries.findByUser(meId, q == null ? "" : q.trim());
    }

    @Transactional(readOnly = true)
    public Set<Long> myFilmIds(Long meId) {
        return new HashSet<>(entries.findFilmIdsByUser(meId));
    }

    /**
     * Коллекция другого пользователя. Доступна, только если он у меня в друзьях
     * и сам открыл свою коллекцию в настройках.
     */
    @Transactional(readOnly = true)
    public List<CollectionEntry> userCollection(Long meId, Long userId, String q) {
        User other = users.findById(userId).orElseThrow(() -> ApiException.notFound("Пользователь не найден"));
        if (!other.getId().equals(meId)) {
            if (!friendships.existsByOwnerIdAndFriendId(meId, userId)) {
                throw ApiException.forbidden("Коллекцию можно смотреть только у друзей");
            }
            if (!other.isCollectionPublic()) {
                throw ApiException.forbidden("Пользователь скрыл свою коллекцию");
            }
        }
        return entries.findByUser(userId, q == null ? "" : q.trim());
    }

    @Transactional
    public CollectionEntry add(User me, Long filmId) {
        Film film = films.findById(filmId).orElseThrow(() -> ApiException.notFound("Фильм не найден"));
        if (entries.existsByUserIdAndFilmId(me.getId(), filmId)) {
            throw ApiException.conflict("Фильм уже в вашей коллекции");
        }
        return entries.save(new CollectionEntry(me, film));
    }

    @Transactional
    public CollectionEntry update(Long meId, Long entryId, CollectionUpdateRequest req) {
        CollectionEntry entry = entries.findByIdAndUserId(entryId, meId)
                .orElseThrow(() -> ApiException.notFound("Запись не найдена"));
        entry.setStatus(req.status());
        entry.setRating(req.rating());
        entries.flush();
        recalcRating(entry.getFilm());
        return entry;
    }

    @Transactional
    public void remove(Long meId, Long entryId) {
        CollectionEntry entry = entries.findByIdAndUserId(entryId, meId)
                .orElseThrow(() -> ApiException.notFound("Запись не найдена"));
        Film film = entry.getFilm();
        entries.delete(entry);
        entries.flush();
        recalcRating(film);
    }

    /** Средняя оценка считается заново по всем коллекциям: без накопления ошибок округления. */
    private void recalcRating(Film film) {
        Object[] row = entries.ratingStats(film.getId()).get(0);
        Double avg = (Double) row[0];
        long count = ((Number) row[1]).longValue();
        film.setRatingStats(avg == null ? 0 : avg, (int) count);
    }
}
