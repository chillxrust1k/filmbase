package io.github.chillxrust1k.filmbase.config;

import io.github.chillxrust1k.filmbase.domain.*;
import io.github.chillxrust1k.filmbase.repository.CollectionEntryRepository;
import io.github.chillxrust1k.filmbase.repository.FilmRepository;
import io.github.chillxrust1k.filmbase.repository.FriendshipRepository;
import io.github.chillxrust1k.filmbase.repository.UserRepository;
import io.github.chillxrust1k.filmbase.service.CollectionService;
import io.github.chillxrust1k.filmbase.web.dto.Dtos.CollectionUpdateRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Наполняет пустую базу демо-данными. Постеры подгружаются по ссылкам из Википедии,
 * права на них принадлежат правообладателям фильмов.
 */
@Component
@ConditionalOnProperty(name = "filmbase.seed-demo-data", havingValue = "true")
public class DemoDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private final UserRepository users;
    private final FilmRepository films;
    private final FriendshipRepository friendships;
    private final CollectionEntryRepository entries;
    private final CollectionService collectionService;
    private final PasswordEncoder encoder;

    public DemoDataSeeder(UserRepository users, FilmRepository films, FriendshipRepository friendships,
                          CollectionEntryRepository entries, CollectionService collectionService,
                          PasswordEncoder encoder) {
        this.users = users;
        this.films = films;
        this.friendships = friendships;
        this.entries = entries;
        this.collectionService = collectionService;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (users.count() > 0) {
            return;
        }
        log.info("Пустая база: добавляю демо-данные");

        User admin = users.save(new User("admin", "admin@filmbase.local", encoder.encode("admin123"), Role.ADMIN));
        User anna = users.save(new User("anna", "anna@filmbase.local", encoder.encode("demo123"), Role.USER));
        User max = users.save(new User("max", "max@filmbase.local", encoder.encode("demo123"), Role.USER));
        User kate = users.save(new User("kate", "kate@filmbase.local", encoder.encode("demo123"), Role.USER));
        for (User u : List.of(anna, max, kate)) {
            u.setAllowFriendRequests(true);
            u.setCollectionPublic(true);
        }
        kate.setCollectionPublic(false);

        List<Film> catalog = films.saveAll(List.of(
                new Film("Интерстеллар", "Кристофер Нолан", "Фантастика",
                        "Группа исследователей отправляется через червоточину в поисках нового дома для человечества.", 2014,
                        "https://upload.wikimedia.org/wikipedia/en/b/bc/Interstellar_film_poster.jpg"),
                new Film("Начало", "Кристофер Нолан", "Фантастика",
                        "Вор, крадущий идеи из снов, получает задание наоборот — внедрить мысль.", 2010,
                        "https://upload.wikimedia.org/wikipedia/en/2/2e/Inception_%282010%29_theatrical_poster.jpg"),
                new Film("Остров проклятых", "Мартин Скорсезе", "Триллер",
                        "Два маршала расследуют исчезновение пациентки из психиатрической клиники на острове.", 2010,
                        "https://upload.wikimedia.org/wikipedia/en/7/76/Shutterislandposter.jpg"),
                new Film("Паразиты", "Пон Джун-хо", "Драма",
                        "Бедная семья по одному устраивается работать в дом богачей.", 2019,
                        "https://upload.wikimedia.org/wikipedia/en/5/53/Parasite_%282019_film%29.png"),
                new Film("Унесённые призраками", "Хаяо Миядзаки", "Анимация",
                        "Девочка Тихиро попадает в мир духов и пытается спасти родителей.", 2001,
                        "https://upload.wikimedia.org/wikipedia/en/d/db/Spirited_Away_Japanese_poster.png"),
                new Film("Бегущий по лезвию 2049", "Дени Вильнёв", "Фантастика",
                        "Офицер полиции находит тайну, способную погрузить общество в хаос.", 2017,
                        "https://upload.wikimedia.org/wikipedia/en/9/9b/Blade_Runner_2049_poster.png"),
                new Film("Зелёная миля", "Фрэнк Дарабонт", "Драма",
                        "Надзиратель блока смертников знакомится с необычным заключённым.", 1999,
                        "https://upload.wikimedia.org/wikipedia/en/e/e2/The_Green_Mile_%28movie_poster%29.jpg"),
                new Film("Одержимость", "Дэмьен Шазелл", "Драма",
                        "Молодой барабанщик и жёсткий преподаватель джаза.", 2014,
                        "https://upload.wikimedia.org/wikipedia/en/0/01/Whiplash_poster.jpg"),
                new Film("Достать ножи", "Райан Джонсон", "Детектив",
                        "Детектив расследует смерть известного автора детективов.", 2019,
                        "https://upload.wikimedia.org/wikipedia/en/1/1f/Knives_Out_poster.jpeg"),
                new Film("Дюна", "Дени Вильнёв", "Фантастика",
                        "Пол Атрейдес прибывает на опасную пустынную планету Арракис.", 2021,
                        "https://upload.wikimedia.org/wikipedia/en/8/8e/Dune_%282021_film%29.jpg")
        ));

        friendships.save(new Friendship(anna, max));
        friendships.save(new Friendship(anna, kate));
        friendships.save(new Friendship(max, anna));

        rate(anna, catalog.get(0), WatchStatus.WATCHED, 10);
        rate(anna, catalog.get(3), WatchStatus.WATCHED, 9);
        rate(anna, catalog.get(4), WatchStatus.WATCHED, 9);
        rate(anna, catalog.get(9), WatchStatus.PLANNED, null);
        rate(max, catalog.get(0), WatchStatus.WATCHED, 8);
        rate(max, catalog.get(1), WatchStatus.WATCHED, 9);
        rate(max, catalog.get(5), WatchStatus.WATCHING, null);
        rate(max, catalog.get(8), WatchStatus.WATCHED, 7);
        rate(kate, catalog.get(6), WatchStatus.WATCHED, 10);
        rate(kate, catalog.get(7), WatchStatus.DROPPED, 5);
    }

    private void rate(User user, Film film, WatchStatus status, Integer rating) {
        CollectionEntry entry = collectionService.add(user, film.getId());
        collectionService.update(user.getId(), entry.getId(), new CollectionUpdateRequest(status, rating));
    }
}
