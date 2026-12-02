package by.ruslan.radzevich.commons.dto;

import java.time.Instant;
import lombok.Builder;


@Builder
public record UserDto(

    String id,
    Long telegramUserId,
    Long chatId,
    String username,
    String firstName,
    String lastName,
    Instant createdAt,
    Instant lastActivityAt) {


}
