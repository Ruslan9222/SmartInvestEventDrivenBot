package by.ruslan.radzevich.coreservice.watchlist;

import by.ruslan.radzevich.commons.dto.WatchlistItemDto;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WatchlistService {

    private final WatchlistRepository repository;

    @Transactional
    public WatchlistItemDto addCoin(String userId, String coinId) {
        if (repository.existsByUserIdAndCoinId(userId, coinId)) {
            return toDto(repository.findByUserIdAndCoinId(userId, coinId).orElseThrow());
        }
        WatchlistItem item = repository.save(WatchlistItem.builder()
                .userId(userId).coinId(coinId.toLowerCase()).build());
        return toDto(item);
    }

    @Transactional
    public boolean removeCoin(String userId, String coinId) {
        if (!repository.existsByUserIdAndCoinId(userId, coinId)) return false;
        repository.deleteByUserIdAndCoinId(userId, coinId);
        return true;
    }

    @Transactional(readOnly = true)
    public List<WatchlistItemDto> getWatchlist(String userId) {
        return repository.findByUserIdOrderByAddedAtDesc(userId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public boolean isInWatchlist(String userId, String coinId) {
        return repository.existsByUserIdAndCoinId(userId, coinId);
    }

    private WatchlistItemDto toDto(WatchlistItem item) {
        return WatchlistItemDto.builder()
                .id(item.getId())
                .userId(item.getUserId())
                .coinId(item.getCoinId())
                .addedAt(item.getAddedAt())
                .build();
    }
}
