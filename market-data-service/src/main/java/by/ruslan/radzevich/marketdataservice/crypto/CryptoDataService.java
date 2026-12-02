package by.ruslan.radzevich.marketdataservice.crypto;

import by.ruslan.radzevich.commons.dto.CoinListItem;
import by.ruslan.radzevich.commons.dto.CoinMarketDto;
import by.ruslan.radzevich.commons.dto.CoinPriceDto;
import java.util.List;

public interface CryptoDataService {
    List<CoinPriceDto> getPrices(String coinIds, String currency);
    List<CoinMarketDto> getTopCoins(String currency, int limit, int page);
    List<CoinMarketDto> getCoinMarkets(String coinIds, String currency);
    List<CoinListItem> searchCoins(String query);
    List<String> getSupportedCurrencies();
    boolean isApiAvailable();
}
