package by.ruslan.radzevich.tgbotservice.client;

import by.ruslan.radzevich.commons.dto.ApiResponse;
import by.ruslan.radzevich.commons.dto.CoinMarketDto;
import by.ruslan.radzevich.commons.dto.CoinPriceDto;
import java.util.List;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange
public interface MarketDataClient {

    @GetExchange("/api/v1/crypto/prices")
    ApiResponse<List<CoinPriceDto>> getPrices(
        @RequestParam("ids") String ids,
        @RequestParam("currency") String currency
    );

    @GetExchange("/api/v1/crypto/top")
    ApiResponse<List<CoinMarketDto>> getTopCoins(
        @RequestParam("currency") String currency,
        @RequestParam("limit") int limit
    );

    @GetExchange("/api/v1/crypto/markets")
    ApiResponse<List<CoinMarketDto>> getCoinMarkets(
        @RequestParam("ids") String ids,
        @RequestParam("currency") String currency
    );
}
