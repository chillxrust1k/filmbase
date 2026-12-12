package io.github.chillxrust1k.filmbase.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String login;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Role role = Role.USER;

    /** Могут ли другие пользователи добавлять меня в друзья. */
    @Column(name = "allow_friend_requests", nullable = false)
    private boolean allowFriendRequests;

    /** Могут ли друзья смотреть мою коллекцию. */
    @Column(name = "collection_public", nullable = false)
    private boolean collectionPublic;

    protected User() {
    }

    public User(String login, String email, String passwordHash, Role role) {
        this.login = login;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public Long getId() { return id; }
    public String getLogin() { return login; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public Role getRole() { return role; }
    public boolean isAllowFriendRequests() { return allowFriendRequests; }
    public void setAllowFriendRequests(boolean allowFriendRequests) { this.allowFriendRequests = allowFriendRequests; }
    public boolean isCollectionPublic() { return collectionPublic; }
    public void setCollectionPublic(boolean collectionPublic) { this.collectionPublic = collectionPublic; }
}
