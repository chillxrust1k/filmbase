package io.github.chillxrust1k.filmbase.domain;

import jakarta.persistence.*;

/** Односторонняя связь «owner добавил friend в друзья». */
@Entity
@Table(name = "friendships", uniqueConstraints = @UniqueConstraint(columnNames = {"owner_id", "friend_id"}))
public class Friendship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id")
    private User owner;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "friend_id")
    private User friend;

    protected Friendship() {
    }

    public Friendship(User owner, User friend) {
        this.owner = owner;
        this.friend = friend;
    }

    public Long getId() { return id; }
    public User getOwner() { return owner; }
    public User getFriend() { return friend; }
}
