package io.github.chillxrust1k.filmbase.service;

import io.github.chillxrust1k.filmbase.domain.Role;
import io.github.chillxrust1k.filmbase.domain.User;
import io.github.chillxrust1k.filmbase.repository.UserRepository;
import io.github.chillxrust1k.filmbase.web.dto.Dtos.PasswordChangeRequest;
import io.github.chillxrust1k.filmbase.web.dto.Dtos.RegisterRequest;
import io.github.chillxrust1k.filmbase.web.dto.Dtos.SettingsRequest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String login) {
        User u = users.findByLogin(login)
                .orElseThrow(() -> new UsernameNotFoundException(login));
        return org.springframework.security.core.userdetails.User
                .withUsername(u.getLogin())
                .password(u.getPasswordHash())
                .roles(u.getRole().name())
                .build();
    }

    @Transactional
    public User register(RegisterRequest req) {
        if (users.existsByLoginIgnoreCase(req.login())) {
            throw ApiException.conflict("Пользователь с таким логином уже существует");
        }
        if (users.existsByEmailIgnoreCase(req.email())) {
            throw ApiException.conflict("Пользователь с таким email уже существует");
        }
        return users.save(new User(req.login(), req.email().toLowerCase(),
                passwordEncoder.encode(req.password()), Role.USER));
    }

    @Transactional
    public User updateSettings(User me, SettingsRequest req) {
        me.setAllowFriendRequests(req.allowFriendRequests());
        me.setCollectionPublic(req.collectionPublic());
        return users.save(me);
    }

    @Transactional
    public void changePassword(User me, PasswordChangeRequest req) {
        if (!passwordEncoder.matches(req.oldPassword(), me.getPasswordHash())) {
            throw ApiException.badRequest("Старый пароль введён неверно");
        }
        me.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        users.save(me);
    }
}
