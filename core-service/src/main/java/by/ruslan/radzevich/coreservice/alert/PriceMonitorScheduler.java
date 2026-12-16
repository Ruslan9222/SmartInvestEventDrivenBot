package by.ruslan.radzevich.coreservice.alert;

import by.ruslan.radzevich.commons.dto.ApiResponseDto;
import by.ruslan.radzevich.commons.dto.CoinPriceDto;
import by.ruslan.radzevich.commons.event.PriceAlertEvent;
import by.ruslan.radzevich.coreservice.client.MarketDataClient;
import by.ruslan.radzevich.coreservice.kafka.AlertEventProducer;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PriceMonitorScheduler {

    private final PriceAlertService priceAlertService;
    private final MarketDataClient marketDataClient;
    private final AlertEventProducer alertEventProducer;

    @Scheduled(fixedDelayString = "${alert.check-interval-ms:30000}")
    public void checkAlerts() {
        List<PriceAlert> active = priceAlertService.getAllActiveAlerts();
        if (active.isEmpty()) {
            return;
        }

        Map<String, List<PriceAlert>> byCurrency = active.stream()
            .collect(Collectors.groupingBy(PriceAlert::getCurrency));

        for (Map.Entry<String, List<PriceAlert>> entry : byCurrency.entrySet()) {
            String currency = entry.getKey();
            List<PriceAlert> alerts = entry.getValue();
            String coinIds = alerts.stream().map(PriceAlert::getCoinId).distinct()
                .collect(Collectors.joining(","));

            try {
                ApiResponseDto<List<CoinPriceDto>> response = marketDataClient.getPrices(coinIds,
                    currency);
                if (response == null || !response.success() || response.data() == null
                    || response.data().isEmpty()) {
                    continue;
                }
                List<CoinPriceDto> prices = response.data();

                Map<String, BigDecimal> priceMap = prices.stream()
                    .filter(price -> price.price() != null)
                    .collect(Collectors.toMap(CoinPriceDto::id, CoinPriceDto::price));

                for (PriceAlert alert : alerts) {
                    BigDecimal current = priceMap.get(alert.getCoinId());
                    if (current != null && isTriggered(alert, current)) {
                        triggerAlert(alert, current);
                    }
                }
            } catch (Exception e) {
                log.error("Error checking alerts for currency={}: {}", currency, e.getMessage(), e);
            }
        }
    }

    private boolean isTriggered(PriceAlert alert, BigDecimal price) {
        return switch (alert.getDirection()) {
            case ABOVE -> price.compareTo(alert.getTargetPrice()) >= 0;
            case BELOW -> price.compareTo(alert.getTargetPrice()) <= 0;
        };
    }

    private void triggerAlert(PriceAlert alert, BigDecimal currentPrice) {
        log.info("Alert triggered: {} {} -> {} (id={})",
            alert.getCoinId(), alert.getTargetPrice(), currentPrice, alert.getId());

        PriceAlertEvent event = PriceAlertEvent.builder()
            .alertId(alert.getId())
            .userId(alert.getUserId())
            .coinId(alert.getCoinId())
            .targetPrice(alert.getTargetPrice())
            .currentPrice(currentPrice)
            .currency(alert.getCurrency())
            .direction(alert.getDirection().name())
            .triggeredAt(Instant.now())
            .build();

        alertEventProducer.sendAlertEvent(event);
        priceAlertService.deactivateAlert(alert.getId());
    }
}
