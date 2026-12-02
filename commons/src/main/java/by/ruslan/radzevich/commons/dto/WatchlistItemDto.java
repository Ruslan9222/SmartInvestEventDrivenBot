package by.ruslan.radzevich.commons.dto;

import java.time.Instant;
import lombok.Builder;

@Builder
public record WatchlistItemDto(
    Long id,
    String userId,
    String coinId,
    Instant addedAt
) {}