package by.ruslan.radzevich.userservice.service;

import by.ruslan.radzevich.commons.dto.UserDto;
import by.ruslan.radzevich.userservice.domain.User;
import by.ruslan.radzevich.userservice.exception.UserException;
import by.ruslan.radzevich.userservice.mapper.UserMapper;
import by.ruslan.radzevich.userservice.repo.UserRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository repository;
    private final UserMapper userMapper;

    @Transactional
    public UserDto registerOrUpdate(
        Long chatId,
        Long telegramUserId,
        String username,
        String firstName,
        String lastName) {

        User user = repository.findByChatId(chatId)
            .orElseGet(() -> User.builder().chatId(chatId).build());

        boolean isNew = (user.getId() == null);

        userMapper.updateEntityFromParams(telegramUserId, username, firstName, lastName, user);
        user.setLastActivityAt(Instant.now());

        User savedUser = repository.save(user);

        if (isNew) {
            log.info("Created user: id={}, chatId={}", savedUser.getId(), chatId);
        }

        return userMapper.toDto(savedUser);
    }

    @Transactional(readOnly = true)
    public UserDto getByChatId(Long chatId) {
        return repository.findByChatId(chatId)
            .map(userMapper::toDto)
            .orElseThrow(() -> new UserException("User not found with chatId: " + chatId));
    }

    @Transactional(readOnly = true)
    public UserDto getById(String userId) {
        return repository.findById(userId)
            .map(userMapper::toDto)
            .orElseThrow(() -> new UserException("User not found with id: " + userId));
    }
}
