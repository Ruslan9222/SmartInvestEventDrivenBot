package by.ruslan.radzevich.commons.dto;


import java.math.BigDecimal;
import lombok.Builder;

@Builder
public record CoinPriceDto(

    String id,
    String symbol,
    String name,
    BigDecimal price,
    String currency,
    BigDecimal marketCap,
    BigDecimal volume24h,
    BigDecimal priceChange24h,
    BigDecimal priceChangePercentage24h,
    String lastUpdated) {

}