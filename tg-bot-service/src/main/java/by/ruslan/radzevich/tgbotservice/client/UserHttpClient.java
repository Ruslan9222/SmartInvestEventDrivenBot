package by.ruslan.radzevich.tgbotservice.client;

import by.ruslan.radzevich.commons.dto.ApiResponseDto;
import by.ruslan.radzevich.commons.dto.UserDto;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

@HttpExchange
public interface UserHttpClient {

    @PostExchange("/api/v1/users/register")
    ApiResponseDto<UserDto> register(@RequestParam("chatId") long chatId,
        @RequestParam(value = "telegramUserId", required = false) Long telegramUserId,
        @RequestParam(value = "username", required = false) String username,
        @RequestParam(value = "firstName", required = false) String firstName,
        @RequestParam(value = "lastName", required = false) String lastName);

    @GetExchange("/api/v1/users/{userId}")
    ApiResponseDto<UserDto> getById(@PathVariable("userId") String userId);

    @GetExchange("/api/v1/users/by-chat/{chatId}")
    ApiResponseDto<UserDto> getByChatId(@PathVariable("chatId") long chatId);
}
