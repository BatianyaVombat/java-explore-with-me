package ru.practicum.user;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.exception.DataConsistencyException;
import ru.practicum.exception.NotFoundException;
import ru.practicum.user.dto.NewUserRequest;
import ru.practicum.user.dto.UserDto;
import ru.practicum.user.dto.UserMapper;

import java.util.ArrayList;
import java.util.Collection;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRep;

    @SuppressWarnings("unused") //пригодится позже
    public UserDto getUserById(Long userId) {
        User findedUser = userRep.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id = " + userId + " не найден"));

        return UserMapper.toResponse(findedUser);
    }

    public Collection<UserDto> getUsersInfo(ArrayList<Long> ids, int from, int size) {
        if (ids != null && !ids.isEmpty()) {
            return userRep.findAll().stream()
                    .filter(user -> ids.contains(user.getId()))
                    .map(UserMapper::toResponse)
                    .toList();
        }

        return userRep.findAll().stream()
                .skip(from)
                .limit(size)
                .map(UserMapper::toResponse)
                .toList();
    }

    public UserDto createUser(NewUserRequest request) {
        if (userRep.existsByEmail(request.getEmail())) {
            throw new DataConsistencyException("Email должен быть уникальным");
        }

        User newUser = UserMapper.toEntity(request);

        return UserMapper.toResponse(userRep.save(newUser));
    }

    public void deleteUser(Long userId) {
        User deletedUser = userRep.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id = " + userId + " не найден"));

        userRep.delete(deletedUser);
    }
}
