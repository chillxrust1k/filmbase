package io.github.chillxrust1k.filmbase.domain;

import jakarta.persistence.*;

import java.time.Instant;

/** Фильм в коллекции конкретного пользователя: статус просмотра и личная оценка. */
@Entity
@Table(name = "collection_entries", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "film_id"}))
public class CollectionEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "film_id")
    private Film film;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private WatchStatus status = WatchStatus.NONE;

    /** Оценка 1–10 или null, если пользователь ещё не оценил фильм. */
    private Integer rating;

    @Column(name = "added_at", nullable = false)
    private Instant addedAt = Instant.now();

    protected CollectionEntry() {
    }

    public CollectionEntry(User user, Film film) {
        this.user = user;
        this.film = film;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public Film getFilm() { return film; }
    public WatchStatus getStatus() { return status; }
    public void setStatus(WatchStatus status) { this.status = status; }
    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }
    public Instant getAddedAt() { return addedAt; }
}
