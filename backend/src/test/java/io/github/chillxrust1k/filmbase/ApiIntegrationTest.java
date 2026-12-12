package io.github.chillxrust1k.filmbase;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.chillxrust1k.filmbase.domain.Film;
import io.github.chillxrust1k.filmbase.domain.Role;
import io.github.chillxrust1k.filmbase.domain.User;
import io.github.chillxrust1k.filmbase.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired UserRepository users;
    @Autowired FilmRepository films;
    @Autowired FriendshipRepository friendships;
    @Autowired CollectionEntryRepository entries;
    @Autowired PasswordEncoder encoder;

    Film film;

    @BeforeEach
    void setUp() {
        entries.deleteAll();
        friendships.deleteAll();
        films.deleteAll();
        users.deleteAll();
        users.save(new User("admin", "admin@test.local", encoder.encode("admin123"), Role.ADMIN));
        film = films.save(new Film("Интерстеллар", "Нолан", "Фантастика", "", 2014, null));
    }

    @Test
    void registerHashesPasswordAndLoginWorks() throws Exception {
        register("anna", "secret1");

        assertThat(users.findByLogin("anna").orElseThrow().getPasswordHash())
                .isNotEqualTo("secret1")
                .startsWith("$2");

        MockHttpSession session = login("anna", "secret1");
        mvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.login").value("anna"));
    }

    @Test
    void duplicateLoginIsRejected() throws Exception {
        register("anna", "secret1");
        mvc.perform(post("/api/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"anna\",\"email\":\"other@test.local\",\"password\":\"secret1\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void wrongPasswordGives401() throws Exception {
        register("anna", "secret1");
        mvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"anna\",\"password\":\"nope\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void sessionsOfDifferentUsersDoNotMix() throws Exception {
        register("anna", "secret1");
        register("max", "secret1");
        MockHttpSession anna = login("anna", "secret1");
        MockHttpSession max = login("max", "secret1");

        mvc.perform(get("/api/auth/me").session(anna)).andExpect(jsonPath("$.login").value("anna"));
        mvc.perform(get("/api/auth/me").session(max)).andExpect(jsonPath("$.login").value("max"));
    }

    @Test
    void collectionRequiresLogin() throws Exception {
        mvc.perform(get("/api/me/films")).andExpect(status().isUnauthorized());
    }

    @Test
    void onlyAdminCanAddFilms() throws Exception {
        String body = "{\"title\":\"Дюна\",\"director\":\"Вильнёв\",\"genre\":\"Фантастика\",\"year\":2021}";
        register("anna", "secret1");

        mvc.perform(post("/api/films").session(login("anna", "secret1")).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());

        mvc.perform(post("/api/films").session(login("admin", "admin123")).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Дюна"));
    }

    @Test
    void ratingIsAveragedOverUsers() throws Exception {
        register("anna", "secret1");
        register("max", "secret1");
        rateFilm(login("anna", "secret1"), 10);
        MockHttpSession max = login("max", "secret1");
        long maxEntry = rateFilm(max, 7);

        mvc.perform(get("/api/films"))
                .andExpect(jsonPath("$[0].rating").value(8.5))
                .andExpect(jsonPath("$[0].ratingCount").value(2));

        // повторная оценка не увеличивает число оценок
        mvc.perform(patch("/api/me/films/entries/" + maxEntry).session(max).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"WATCHED\",\"rating\":9}"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/films"))
                .andExpect(jsonPath("$[0].rating").value(9.5))
                .andExpect(jsonPath("$[0].ratingCount").value(2));

        // удаление из коллекции убирает и оценку
        mvc.perform(delete("/api/me/films/entries/" + maxEntry).session(max).with(csrf()))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/films"))
                .andExpect(jsonPath("$[0].rating").value(10.0))
                .andExpect(jsonPath("$[0].ratingCount").value(1));
    }

    @Test
    void privateCollectionIsHiddenEvenFromFriends() throws Exception {
        register("anna", "secret1");
        register("max", "secret1");
        MockHttpSession max = login("max", "secret1");
        MockHttpSession anna = login("anna", "secret1");
        long maxId = users.findByLogin("max").orElseThrow().getId();

        // max разрешает дружбу, но коллекцию пока скрывает
        settings(max, true, false);
        mvc.perform(post("/api/friends/" + maxId).session(anna).with(csrf())).andExpect(status().isCreated());
        mvc.perform(get("/api/users/" + maxId + "/films").session(anna)).andExpect(status().isForbidden());

        settings(max, true, true);
        mvc.perform(get("/api/users/" + maxId + "/films").session(anna)).andExpect(status().isOk());
    }

    @Test
    void cannotAddUserWhoDisabledFriendRequests() throws Exception {
        register("anna", "secret1");
        register("max", "secret1");
        long maxId = users.findByLogin("max").orElseThrow().getId();
        mvc.perform(post("/api/friends/" + maxId).session(login("anna", "secret1")).with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void postWithoutCsrfTokenIsRejected() throws Exception {
        register("anna", "secret1");
        mvc.perform(post("/api/me/films/" + film.getId()).session(login("anna", "secret1")))
                .andExpect(status().isForbidden());
    }

    // ---------- helpers ----------

    private void register(String login, String password) throws Exception {
        mvc.perform(post("/api/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"" + login + "\",\"email\":\"" + login + "@test.local\",\"password\":\""
                                + password + "\"}"))
                .andExpect(status().isCreated());
    }

    private MockHttpSession login(String login, String password) throws Exception {
        MockHttpSession session = new MockHttpSession();
        mvc.perform(post("/api/auth/login").session(session).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"" + login + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk());
        return session;
    }

    private long rateFilm(MockHttpSession session, int rating) throws Exception {
        MvcResult res = mvc.perform(post("/api/me/films/" + film.getId()).session(session).with(csrf()))
                .andExpect(status().isCreated()).andReturn();
        JsonNode entry = json.readTree(res.getResponse().getContentAsString());
        long id = entry.get("id").asLong();
        mvc.perform(patch("/api/me/films/entries/" + id).session(session).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"WATCHED\",\"rating\":" + rating + "}"))
                .andExpect(status().isOk());
        return id;
    }

    private void settings(MockHttpSession session, boolean allowFriends, boolean collectionPublic) throws Exception {
        mvc.perform(put("/api/me/settings").session(session).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"allowFriendRequests\":" + allowFriends + ",\"collectionPublic\":" + collectionPublic + "}"))
                .andExpect(status().isOk());
    }
}
