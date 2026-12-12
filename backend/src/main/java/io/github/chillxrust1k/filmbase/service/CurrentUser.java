package io.github.chillxrust1k.filmbase.service;

import io.github.chillxrust1k.filmbase.domain.User;
import io.github.chillxrust1k.filmbase.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Достаёт текущего пользователя из сессии Spring Security. */
@Component
public class CurrentUser {

    private final UserRepository users;

    public CurrentUser(UserRepository users) {
        this.users = users;
    }

    public User get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Нужно войти в аккаунт");
        }
        return users.findByLogin(auth.getName())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Нужно войти в аккаунт"));
    }

    public Long id() {
        return get().getId();
    }
}
