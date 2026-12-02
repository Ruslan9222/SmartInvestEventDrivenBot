package by.ruslan.radzevich.coreservice.controller;

import by.ruslan.radzevich.commons.dto.ApiResponse;
import by.ruslan.radzevich.commons.dto.WatchlistItemDto;
import by.ruslan.radzevich.coreservice.watchlist.WatchlistService;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Watchlist")
@RestController
@RequestMapping("/api/v1/watchlist")
@RequiredArgsConstructor
public class WatchlistController {

    private final WatchlistService watchlistService;

    @PostMapping
    public ApiResponse<WatchlistItemDto> addCoin(@RequestParam String userId, @RequestParam String coinId) {
        return ApiResponse.ok(watchlistService.addCoin(userId, coinId));
    }

    @DeleteMapping
    public ApiResponse<Boolean> removeCoin(@RequestParam String userId, @RequestParam String coinId) {
        return ApiResponse.ok(watchlistService.removeCoin(userId, coinId));
    }

    @GetMapping
    public ApiResponse<List<WatchlistItemDto>> getWatchlist(@RequestParam String userId) {
        return ApiResponse.ok(watchlistService.getWatchlist(userId));
    }

    @GetMapping("/check")
    public ApiResponse<Boolean> isInWatchlist(@RequestParam String userId, @RequestParam String coinId) {
        return ApiResponse.ok(watchlistService.isInWatchlist(userId, coinId));
    }
}
