package by.ruslan.radzevich.userservice.api;

import by.ruslan.radzevich.commons.dto.ApiResponse;
import by.ruslan.radzevich.commons.dto.UserDto;
import by.ruslan.radzevich.userservice.service.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Users")
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public ApiResponse<UserDto> register(
        @RequestParam long chatId,
        @RequestParam(required = false) Long telegramUserId,
        @RequestParam(required = false) String username,
        @RequestParam(required = false) String firstName,
        @RequestParam(required = false) String lastName) {

        UserDto user = userService.registerOrUpdate(
            chatId, telegramUserId, username, firstName, lastName);
        return ApiResponse.ok(user);
    }

    @GetMapping("/by-chat/{chatId}")
    public ApiResponse<UserDto> getByChatId(@PathVariable long chatId) {
        return ApiResponse.ok(userService.getByChatId(chatId));
    }

    @GetMapping("/{userId}")
    public ApiResponse<UserDto> getById(@PathVariable String userId) {
        return ApiResponse.ok(userService.getById(userId));
    }
}
