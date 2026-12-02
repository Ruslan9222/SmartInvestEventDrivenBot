package by.ruslan.radzevich.commons.dto;

import java.math.BigDecimal;
import java.time.Instant;
import lombok.Builder;

@Builder
public record PriceAlertDto(
    String id,
    String userId,
    String coinId,
    BigDecimal targetPrice,
    String direction,
    String currency,
    boolean active,
    Instant createdAt) {


}
