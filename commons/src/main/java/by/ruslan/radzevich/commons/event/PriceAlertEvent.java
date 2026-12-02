package by.ruslan.radzevich.commons.event;

import java.math.BigDecimal;
import java.time.Instant;
import lombok.Builder;

@Builder
public record PriceAlertEvent(
    String alertId,
    String userId,
    String coinId,
    BigDecimal targetPrice,
    BigDecimal currentPrice,
    String currency,
    String direction,
    Instant triggeredAt
) {
    public PriceAlertEvent {
        if (triggeredAt == null) {
            triggeredAt = Instant.now();
        }
    }
}
