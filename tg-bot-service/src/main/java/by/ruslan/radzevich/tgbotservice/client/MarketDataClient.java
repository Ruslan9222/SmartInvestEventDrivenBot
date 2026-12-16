package by.ruslan.radzevich.tgbotservice.client;

import by.ruslan.radzevich.commons.dto.ApiResponseDto;
import by.ruslan.radzevich.commons.dto.CoinMarketDto;
import by.ruslan.radzevich.commons.dto.CoinPriceDto;
import java.util.List;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange
public interface MarketDataClient {

    @GetExchange("/api/v1/crypto/prices")
    ApiResponseDto<List<CoinPriceDto>> getPrices(
        @RequestParam("ids") String ids,
        @RequestParam("currency") String currency
    );

    @GetExchange("/api/v1/crypto/top")
    ApiResponseDto<List<CoinMarketDto>> getTopCoins(
        @RequestParam("currency") String currency,
        @RequestParam("limit") int limit
    );

    @GetExchange("/api/v1/crypto/markets")
    ApiResponseDto<List<CoinMarketDto>> getCoinMarkets(
        @RequestParam("ids") String ids,
        @RequestParam("currency") String currency
    );
}
