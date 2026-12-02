package by.ruslan.radzevich.tgbotservice.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "telegram.bot")
public class BotProperties {
    private String username;
    private String token;
    private String defaultCurrency = "usd";
}
