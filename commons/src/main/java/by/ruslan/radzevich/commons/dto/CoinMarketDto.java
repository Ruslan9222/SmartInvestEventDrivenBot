package by.ruslan.radzevich.commons.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CoinMarketDto(
    String id,
    String symbol,
    String name,
    @JsonProperty("current_price") BigDecimal currentPrice,
    @JsonProperty("market_cap") BigDecimal marketCap,
    @JsonProperty("market_cap_rank") Integer marketCapRank,
    @JsonProperty("total_volume") BigDecimal totalVolume,
    @JsonProperty("high_24h") BigDecimal high24h,
    @JsonProperty("low_24h") BigDecimal low24h,
    @JsonProperty("price_change_percentage_24h") BigDecimal priceChangePercentage24h,
    @JsonProperty("ath") BigDecimal allTimeHigh
) {}
