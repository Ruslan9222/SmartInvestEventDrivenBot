package by.ruslan.radzevich.marketdataservice.controller;

import by.ruslan.radzevich.commons.dto.ApiResponse;
import by.ruslan.radzevich.commons.dto.CoinListItem;
import by.ruslan.radzevich.commons.dto.CoinMarketDto;
import by.ruslan.radzevich.commons.dto.CoinPriceDto;
import by.ruslan.radzevich.marketdataservice.crypto.CryptoDataService;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Crypto")
@RestController
@RequestMapping("/api/v1/crypto")
@RequiredArgsConstructor
public class CryptoController {

    private final CryptoDataService cryptoDataService;

    @GetMapping("/prices")
    public ApiResponse<List<CoinPriceDto>> getPrices(
            @RequestParam(defaultValue = "bitcoin,ethereum") String ids,
            @RequestParam(defaultValue = "usd") String currency) {
        return ApiResponse.ok(cryptoDataService.getPrices(ids, currency));
    }

    @GetMapping("/top")
    public ApiResponse<List<CoinMarketDto>> getTopCoins(
            @RequestParam(defaultValue = "usd") String currency,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "1") int page) {
        return ApiResponse.ok(cryptoDataService.getTopCoins(currency, Math.max(1, Math.min(limit, 250)), page));
    }

    @GetMapping("/markets")
    public ApiResponse<List<CoinMarketDto>> getCoinMarkets(
            @RequestParam(defaultValue = "bitcoin,ethereum") String ids,
            @RequestParam(defaultValue = "usd") String currency) {
        return ApiResponse.ok(cryptoDataService.getCoinMarkets(ids, currency));
    }

    @GetMapping("/search")
    public ApiResponse<List<CoinListItem>> searchCoins(@RequestParam String query) {
        return ApiResponse.ok(cryptoDataService.searchCoins(query));
    }

    @GetMapping("/currencies")
    public ApiResponse<List<String>> getSupportedCurrencies() {
        return ApiResponse.ok(cryptoDataService.getSupportedCurrencies());
    }

    @GetMapping("/health")
    public ApiResponse<String> health() {
        return cryptoDataService.isApiAvailable()
                ? ApiResponse.ok("CoinGecko API is available")
                : ApiResponse.error("CoinGecko API is not reachable");
    }
}
