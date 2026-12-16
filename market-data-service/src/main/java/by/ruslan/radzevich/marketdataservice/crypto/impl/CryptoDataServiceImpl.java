package by.ruslan.radzevich.marketdataservice.crypto.impl;

import by.ruslan.radzevich.commons.dto.CoinListItemDto;
import by.ruslan.radzevich.commons.dto.CoinMarketDto;
import by.ruslan.radzevich.commons.dto.CoinPriceDto;
import by.ruslan.radzevich.marketdataservice.client.CoinGeckoClient;
import by.ruslan.radzevich.marketdataservice.crypto.CryptoDataService;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CryptoDataServiceImpl implements CryptoDataService {

    private static final String DEFAULT_ORDER = "market_cap_desc";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_INSTANT;
    private final CoinGeckoClient coinGeckoClient;

    @Override
    @Cacheable(value = "prices", key = "#coinIds + '_' + #currency")
    public List<CoinPriceDto> getPrices(String coinIds, String currency) {
        Map<String, Map<String, Object>> raw = coinGeckoClient.getSimplePrices(coinIds, currency);
        if (raw == null || raw.isEmpty()) return Collections.emptyList();
        return raw.entrySet().stream()
                .map(entry -> mapPrice(entry.getKey(), entry.getValue(), currency))
                .toList();
    }

    @Override
    @Cacheable(value = "topCoins", key = "#currency + '_' + #limit + '_' + #page")
    public List<CoinMarketDto> getTopCoins(String currency, int limit, int page) {
        return coinGeckoClient.getCoinsMarkets(currency, null, DEFAULT_ORDER, limit, page);
    }

    @Override
    @Cacheable(value = "coinMarkets", key = "#coinIds + '_' + #currency")
    public List<CoinMarketDto> getCoinMarkets(String coinIds, String currency) {
        return coinGeckoClient.getCoinsMarkets(currency, coinIds, DEFAULT_ORDER, 250, 1);
    }

    @Override
    @Cacheable(value = "coinsList")
    public List<CoinListItemDto> searchCoins(String query) {
        List<CoinListItemDto> all = coinGeckoClient.getCoinsList();
        if (all == null) return Collections.emptyList();
        String q = query.toLowerCase();
        return all.stream()
                .filter(coin -> coin.name().toLowerCase().contains(q)
                        || coin.symbol().toLowerCase().contains(q)
                        || coin.id().toLowerCase().contains(q))
                .limit(50).toList();
    }

    @Override
    @Cacheable(value = "supportedCurrencies")
    public List<String> getSupportedCurrencies() {
        return coinGeckoClient.getSupportedVsCurrencies();
    }

    @Override
    public boolean isApiAvailable() {
        return coinGeckoClient.ping();
    }

    private CoinPriceDto mapPrice(String coinId, Map<String, Object> data, String currency) {
        return CoinPriceDto.builder()
                .id(coinId).currency(currency)
                .price(toBd(data.get(currency)))
                .marketCap(toBd(data.get(currency + "_market_cap")))
                .volume24h(toBd(data.get(currency + "_24h_vol")))
                .priceChangePercentage24h(toBd(data.get(currency + "_24h_change")))
                .lastUpdated(fmtTs(data.get("last_updated_at")))
                .build();
    }

    private BigDecimal toBd(Object value) {
        if (value == null) return null;
        if (value instanceof Number number) {
            return BigDecimal.valueOf(number.doubleValue());
        }
        try {
            return new BigDecimal(value.toString());
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private String fmtTs(Object value) {
        if (value == null) return null;
        try {
            long epoch = ((Number) value).longValue();
            return Instant.ofEpochSecond(epoch).atOffset(ZoneOffset.UTC).format(FORMATTER);
        } catch (Exception ignored) {
            return value.toString();
        }
    }
}
