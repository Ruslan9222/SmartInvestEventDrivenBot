package by.ruslan.radzevich.marketdataservice.client.impl;


import by.ruslan.radzevich.commons.dto.CoinListItemDto;
import by.ruslan.radzevich.commons.dto.CoinMarketDto;
import by.ruslan.radzevich.marketdataservice.client.CoinGeckoClient;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Slf4j
@Component
@RequiredArgsConstructor
public class CoinGeckoClientImpl implements CoinGeckoClient {

    private final RestClient coinGeckoRestClient;

    @Override
    public boolean ping() {
        try {
            coinGeckoRestClient.get().uri("/ping").retrieve().body(Map.class);
            return true;
        } catch (RestClientException e) {
            log.warn("CoinGecko API ping failed: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public Map<String, Map<String, Object>> getSimplePrices(String coinIds, String vsCurrency) {
        return coinGeckoRestClient.get()
                .uri(uri -> uri.path("/simple/price")
                        .queryParam("ids", coinIds)
                        .queryParam("vs_currencies", vsCurrency)
                        .queryParam("include_market_cap", true)
                        .queryParam("include_24hr_vol", true)
                        .queryParam("include_24hr_change", true)
                        .queryParam("include_last_updated_at", true)
                        .build())
                .retrieve().body(new ParameterizedTypeReference<>() {});
    }

    @Override
    public List<CoinMarketDto> getCoinsMarkets(String vsCurrency, String coinIds, String order, int perPage, int page) {
        return coinGeckoRestClient.get()
                .uri(uri -> {
                    uri.path("/coins/markets")
                            .queryParam("vs_currency", vsCurrency)
                            .queryParam("order", order)
                            .queryParam("per_page", perPage)
                            .queryParam("page", page)
                            .queryParam("sparkline", false)
                            .queryParam("price_change_percentage", "7d,30d");
                    if (coinIds != null && !coinIds.isBlank()) {
                        uri.queryParam("ids", coinIds);
                    }
                    return uri.build();
                })
                .retrieve().body(new ParameterizedTypeReference<>() {});
    }

    @Override
    public List<CoinListItemDto> getCoinsList() {
        return coinGeckoRestClient.get().uri("/coins/list").retrieve().body(new ParameterizedTypeReference<>() {});
    }

    @Override
    public List<String> getSupportedVsCurrencies() {
        return coinGeckoRestClient.get().uri("/simple/supported_vs_currencies").retrieve().body(new ParameterizedTypeReference<>() {});
    }
}
