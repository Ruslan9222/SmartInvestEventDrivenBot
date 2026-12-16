package by.ruslan.radzevich.marketdataservice.client;

import by.ruslan.radzevich.commons.dto.CoinListItemDto;
import by.ruslan.radzevich.commons.dto.CoinMarketDto;
import java.util.List;
import java.util.Map;

public interface CoinGeckoClient {
    boolean ping();
    Map<String, Map<String, Object>> getSimplePrices(String coinIds, String vsCurrency);
    List<CoinMarketDto> getCoinsMarkets(String vsCurrency, String coinIds, String order, int perPage, int page);
    List<CoinListItemDto> getCoinsList();
    List<String> getSupportedVsCurrencies();
}
