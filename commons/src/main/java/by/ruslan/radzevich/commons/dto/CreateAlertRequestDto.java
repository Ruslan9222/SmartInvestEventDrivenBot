package by.ruslan.radzevich.commons.dto;

import by.ruslan.radzevich.commons.enums.AlertDirection;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record CreateAlertRequestDto(
    @NotBlank String userId,
    @NotNull Long chatId,
    @NotBlank String coinId,
    @NotNull @Positive BigDecimal targetPrice,
    AlertDirection direction,
    String currency
) {
    public CreateAlertRequestDto {
        if (direction == null) direction = AlertDirection.ABOVE;
        if (currency == null || currency.isBlank()) currency = "usd";
    }
}
