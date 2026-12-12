package io.github.chillxrust1k.filmbase.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "films", uniqueConstraints = @UniqueConstraint(columnNames = {"title", "release_year"}))
public class Film {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 120)
    private String director;

    @Column(length = 80)
    private String genre;

    @Column(length = 2000)
    private String description;

    @Column(name = "release_year", nullable = false)
    private int year;

    @Column(name = "poster_url", length = 500)
    private String posterUrl;

    /** Средняя оценка пользователей (0, если оценок нет). */
    @Column(nullable = false)
    private double rating;

    @Column(name = "rating_count", nullable = false)
    private int ratingCount;

    protected Film() {
    }

    public Film(String title, String director, String genre, String description, int year, String posterUrl) {
        update(title, director, genre, description, year, posterUrl);
    }

    public void update(String title, String director, String genre, String description, int year, String posterUrl) {
        this.title = title;
        this.director = director;
        this.genre = genre;
        this.description = description;
        this.year = year;
        this.posterUrl = posterUrl;
    }

    public void setRatingStats(double rating, int ratingCount) {
        this.rating = rating;
        this.ratingCount = ratingCount;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDirector() { return director; }
    public String getGenre() { return genre; }
    public String getDescription() { return description; }
    public int getYear() { return year; }
    public String getPosterUrl() { return posterUrl; }
    public double getRating() { return rating; }
    public int getRatingCount() { return ratingCount; }
}
