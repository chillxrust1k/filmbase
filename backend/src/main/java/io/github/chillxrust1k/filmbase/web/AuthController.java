package io.github.chillxrust1k.filmbase.web;

import io.github.chillxrust1k.filmbase.service.ApiException;
import io.github.chillxrust1k.filmbase.service.CurrentUser;
import io.github.chillxrust1k.filmbase.service.UserService;
import io.github.chillxrust1k.filmbase.web.dto.Dtos.LoginRequest;
import io.github.chillxrust1k.filmbase.web.dto.Dtos.RegisterRequest;
import io.github.chillxrust1k.filmbase.web.dto.Dtos.UserDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authManager;
    private final SecurityContextRepository contextRepository;
    private final CurrentUser currentUser;

    public AuthController(UserService userService, AuthenticationManager authManager,
                          SecurityContextRepository contextRepository, CurrentUser currentUser) {
        this.userService = userService;
        this.authManager = authManager;
        this.contextRepository = contextRepository;
        this.currentUser = currentUser;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserDto register(@Valid @RequestBody RegisterRequest req) {
        return UserDto.of(userService.register(req));
    }

    @PostMapping("/login")
    public UserDto login(@Valid @RequestBody LoginRequest req,
                         HttpServletRequest request, HttpServletResponse response) {
        Authentication auth;
        try {
            auth = authManager.authenticate(new UsernamePasswordAuthenticationToken(req.login(), req.password()));
        } catch (AuthenticationException e) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Неверный логин или пароль");
        }
        // новый id сессии после входа — защита от фиксации сессии
        if (request.getSession(false) != null) {
            request.changeSessionId();
        }
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
        contextRepository.saveContext(context, request, response);
        return UserDto.of(currentUser.get());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
        return ResponseEntity.noContent().build();
    }

    /** Текущий пользователь или 204, если никто не вошёл. Заодно выдаёт CSRF-cookie. */
    @GetMapping("/me")
    public ResponseEntity<UserDto> me() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth instanceof AnonymousAuthenticationToken || !auth.isAuthenticated()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(UserDto.of(currentUser.get()));
    }
}
