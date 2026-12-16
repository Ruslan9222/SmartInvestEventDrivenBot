package by.ruslan.radzevich.tgbotservice.kafka;
import by.ruslan.radzevich.commons.dto.ApiResponseDto;
import by.ruslan.radzevich.commons.dto.UserDto;
import by.ruslan.radzevich.commons.event.PriceAlertEvent;
import by.ruslan.radzevich.tgbotservice.client.UserHttpClient;
import by.ruslan.radzevich.tgbotservice.telegram.CryptoHelperBot;
import by.ruslan.radzevich.tgbotservice.telegram.MessageFormatter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AlertEventConsumer {

    private final CryptoHelperBot bot;
    private final MessageFormatter fmt;
    private final UserHttpClient userService;

    @KafkaListener(topics = "${kafka.topic.price-alerts:price-alerts}",
                   groupId = "${spring.kafka.consumer.group-id:crypto-bot-group}")
    public void onAlertEvent(PriceAlertEvent event) {
        log.info("Consumed alert: alertId={}, coin={}, userId={}", event.alertId(), event.coinId(), event.userId());

        ApiResponseDto<UserDto> resp = userService.getById(event.userId());
        if (resp == null || resp.data() == null || resp.data().chatId() == null) {
            log.warn("User not found for userId={}, skipping notification", event.userId());
            return;
        }

        String message = fmt.formatAlertNotification(event);
        bot.sendMd(resp.data().chatId(), message);
    }
}
