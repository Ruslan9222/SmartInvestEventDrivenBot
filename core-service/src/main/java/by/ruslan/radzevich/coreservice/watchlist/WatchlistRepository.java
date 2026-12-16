package by.ruslan.radzevich.coreservice.watchlist;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WatchlistRepository extends JpaRepository<WatchlistItem, Long> {
    List<WatchlistItem> findByUserIdOrderByAddedAtDesc(String userId);
    Optional<WatchlistItem> findByUserIdAndCoinId(String userId, String coinId);
    boolean existsByUserIdAndCoinId(String userId, String coinId);
    void deleteByUserIdAndCoinId(String userId, String coinId);
}
