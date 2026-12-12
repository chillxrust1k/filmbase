package io.github.chillxrust1k.filmbase.service;

import io.github.chillxrust1k.filmbase.domain.Friendship;
import io.github.chillxrust1k.filmbase.domain.User;
import io.github.chillxrust1k.filmbase.repository.FriendshipRepository;
import io.github.chillxrust1k.filmbase.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FriendService {

    private final FriendshipRepository friendships;
    private final UserRepository users;

    public FriendService(FriendshipRepository friendships, UserRepository users) {
        this.friendships = friendships;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<User> friends(Long meId, String q) {
        return friendships.findByOwner(meId, q == null ? "" : q.trim())
                .stream().map(Friendship::getFriend).toList();
    }

    @Transactional(readOnly = true)
    public List<User> candidates(Long meId, String q) {
        return users.findCandidates(meId, q == null ? "" : q.trim());
    }

    @Transactional
    public User add(User me, Long friendId) {
        if (me.getId().equals(friendId)) {
            throw ApiException.badRequest("Нельзя добавить в друзья самого себя");
        }
        User friend = users.findById(friendId).orElseThrow(() -> ApiException.notFound("Пользователь не найден"));
        if (!friend.isAllowFriendRequests()) {
            throw ApiException.forbidden("Пользователь запретил добавлять себя в друзья");
        }
        if (friendships.existsByOwnerIdAndFriendId(me.getId(), friendId)) {
            throw ApiException.conflict("Пользователь уже у вас в друзьях");
        }
        friendships.save(new Friendship(me, friend));
        return friend;
    }

    @Transactional
    public void remove(Long meId, Long friendId) {
        Friendship f = friendships.findByOwnerIdAndFriendId(meId, friendId)
                .orElseThrow(() -> ApiException.notFound("Этого пользователя нет в друзьях"));
        friendships.delete(f);
    }
}
