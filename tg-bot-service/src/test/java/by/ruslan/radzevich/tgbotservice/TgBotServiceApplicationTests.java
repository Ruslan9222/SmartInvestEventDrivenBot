package by.ruslan.radzevich.tgbotservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Profile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.telegram.telegrambots.meta.TelegramBotsApi;

@SpringBootTest
@Profile("!test")
class TgBotServiceApplicationTests {

    @MockitoBean
    private TelegramBotsApi telegramBotsApi;

    @Test
    void contextLoads() {
    }

}
