package by.ruslan.radzevich.userservice.repo;

import by.ruslan.radzevich.userservice.domain.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByChatId(Long chatId);
    Optional<User> findByTelegramUserId(Long telegramUserId);
}
