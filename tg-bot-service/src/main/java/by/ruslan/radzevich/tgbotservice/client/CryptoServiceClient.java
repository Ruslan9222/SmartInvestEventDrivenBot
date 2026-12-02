package by.ruslan.radzevich.tgbotservice.client;

import by.ruslan.radzevich.commons.dto.ApiResponse;
import by.ruslan.radzevich.commons.dto.CreateAlertRequest;
import by.ruslan.radzevich.commons.dto.PriceAlertDto;
import by.ruslan.radzevich.commons.dto.WatchlistItemDto;
import java.util.List;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.DeleteExchange;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

@HttpExchange
public interface CryptoServiceClient {

    @PostExchange("/api/v1/alerts")
    ApiResponse<PriceAlertDto> createAlert(@RequestBody CreateAlertRequest request);

    @GetExchange("/api/v1/alerts")
    ApiResponse<List<PriceAlertDto>> getAlerts(@RequestParam("userId") String userId);

    @DeleteExchange("/api/v1/alerts/{alertId}")
    ApiResponse<Boolean> deleteAlert(
        @PathVariable("alertId") String alertId,
        @RequestParam("userId") String userId
    );

    @PostExchange("/api/v1/watchlist")
    ApiResponse<WatchlistItemDto> addToWatchlist(
        @RequestParam("userId") String userId,
        @RequestParam("coinId") String coinId
    );

    @DeleteExchange("/api/v1/watchlist")
    ApiResponse<Boolean> removeFromWatchlist(
        @RequestParam("userId") String userId,
        @RequestParam("coinId") String coinId
    );

    @GetExchange("/api/v1/watchlist")
    ApiResponse<List<WatchlistItemDto>> getWatchlist(@RequestParam("userId") String userId);

    @GetExchange("/api/v1/watchlist/check")
    ApiResponse<Boolean> isInWatchlist(
        @RequestParam("userId") String userId,
        @RequestParam("coinId") String coinId
    );
}
