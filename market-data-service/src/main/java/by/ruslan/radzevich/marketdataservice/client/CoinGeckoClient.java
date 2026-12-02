package by.ruslan.radzevich.marketdataservice.client;

import by.ruslan.radzevich.commons.dto.CoinListItem;
import by.ruslan.radzevich.commons.dto.CoinMarketDto;
import java.util.List;
import java.util.Map;

public interface CoinGeckoClient {
    boolean ping();
    Map<String, Map<String, Object>> getSimplePrices(String coinIds, String vsCurrency);
    List<CoinMarketDto> getCoinsMarkets(String vsCurrency, String coinIds, String order, int perPage, int page);
    List<CoinListItem> getCoinsList();
    List<String> getSupportedVsCurrencies();
}
