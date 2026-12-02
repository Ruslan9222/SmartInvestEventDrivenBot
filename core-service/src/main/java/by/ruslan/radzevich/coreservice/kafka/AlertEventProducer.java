package by.ruslan.radzevich.coreservice.kafka;


import by.ruslan.radzevich.commons.event.PriceAlertEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AlertEventProducer {

    private final KafkaTemplate<String, PriceAlertEvent> kafkaTemplate;

    @Value("${kafka.topic.price-alerts:price-alerts}")
    private String topic;

    public void sendAlertEvent(PriceAlertEvent event) {
        String key = event.userId();
        log.info("Publishing alert event: alertId={}, coin={}", event.alertId(), event.coinId());
        kafkaTemplate.send(topic, key, event).whenComplete((r, ex) -> {
            if (ex != null) log.error("Failed to send alert event: {}", ex.getMessage(), ex);
        });
    }
}
