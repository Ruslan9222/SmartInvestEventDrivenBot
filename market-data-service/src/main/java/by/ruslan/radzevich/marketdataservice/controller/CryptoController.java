package by.ruslan.radzevich.marketdataservice.controller;

import by.ruslan.radzevich.commons.dto.ApiResponseDto;
import by.ruslan.radzevich.commons.dto.CoinListItemDto;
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
    public ApiResponseDto<List<CoinPriceDto>> getPrices(
            @RequestParam(defaultValue = "bitcoin,ethereum") String ids,
            @RequestParam(defaultValue = "usd") String currency) {
        return ApiResponseDto.ok(cryptoDataService.getPrices(ids, currency));
    }

    @GetMapping("/top")
    public ApiResponseDto<List<CoinMarketDto>> getTopCoins(
            @RequestParam(defaultValue = "usd") String currency,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "1") int page) {
        return ApiResponseDto.ok(cryptoDataService.getTopCoins(currency, Math.max(1, Math.min(limit, 250)), page));
    }

    @GetMapping("/markets")
    public ApiResponseDto<List<CoinMarketDto>> getCoinMarkets(
            @RequestParam(defaultValue = "bitcoin,ethereum") String ids,
            @RequestParam(defaultValue = "usd") String currency) {
        return ApiResponseDto.ok(cryptoDataService.getCoinMarkets(ids, currency));
    }

    @GetMapping("/search")
    public ApiResponseDto<List<CoinListItemDto>> searchCoins(@RequestParam String query) {
        return ApiResponseDto.ok(cryptoDataService.searchCoins(query));
    }

    @GetMapping("/currencies")
    public ApiResponseDto<List<String>> getSupportedCurrencies() {
        return ApiResponseDto.ok(cryptoDataService.getSupportedCurrencies());
    }

    @GetMapping("/health")
    public ApiResponseDto<String> health() {
        return cryptoDataService.isApiAvailable()
                ? ApiResponseDto.ok("CoinGecko API is available")
                : ApiResponseDto.error("CoinGecko API is not reachable");
    }
}
