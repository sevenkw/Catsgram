package ru.yandex.practicum.catsgram.service;

import org.springframework.stereotype.Service;
import ru.yandex.practicum.catsgram.exception.ConditionsNotMetException;
import ru.yandex.practicum.catsgram.exception.DuplicatedDataException;
import ru.yandex.practicum.catsgram.exception.NotFoundException;
import ru.yandex.practicum.catsgram.model.User;

import java.time.Instant;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class UserService {
    private final Map<Long, User> usersMap = new HashMap<>();

    public Collection<User> getUsers() {
        return usersMap.values();
    }

    public Optional<User> findUserById(Long userId) {
        if (usersMap.containsKey(userId)) {
            return Optional.of(usersMap.get(userId));
        }
        return Optional.empty();
    }


    public User createUser(User user) {
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new ConditionsNotMetException("Имейл должен быть указан");
        }

        for (var users : usersMap.values()) {
            if (users.getEmail().equals(user.getEmail())) {
                throw new DuplicatedDataException("Этот имейл уже используется");
            }
        }

        user.setId(getNextId());
        user.setRegistrationDate(Instant.now());

        usersMap.put(user.getId(), user);
        return user;
    }

    public User updateUser(User newUser) {

        if (newUser.getId() == null) {
            throw new ConditionsNotMetException("Id должен быть указан");
        }

        if (usersMap.containsKey(newUser.getId())) {

            var oldUser = usersMap.get(newUser.getId());

            for (var us : usersMap.values()) {
                if (us.getEmail().equals(newUser.getEmail()) && !us.getId().equals(newUser.getId())) {
                    throw new DuplicatedDataException("Этот имейл уже используется");
                }
            }

            if (newUser.getEmail() == null || newUser.getUsername() == null || newUser.getPassword() == null) {
                return oldUser;
            }

            oldUser.setEmail(newUser.getEmail());
            oldUser.setUsername(newUser.getUsername());
            oldUser.setPassword(newUser.getPassword());

            return oldUser;
        }
        //usersMap.put(newUser.getId(), newUser);
        throw new NotFoundException("Пользователь с id = " + newUser.getId() + " не найден");
    }



    private long getNextId() {
        long currentMaxId = usersMap.keySet()
                .stream()
                .mapToLong(id -> id)
                .max()
                .orElse(0);
        return ++currentMaxId;
    }
}
