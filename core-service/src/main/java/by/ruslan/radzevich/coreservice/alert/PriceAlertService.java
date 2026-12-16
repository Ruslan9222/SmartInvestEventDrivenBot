package by.ruslan.radzevich.coreservice.alert;

import by.ruslan.radzevich.commons.dto.CreateAlertRequestDto; // проверьте ваш пакет
import by.ruslan.radzevich.commons.dto.PriceAlertDto;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PriceAlertService {

    private final PriceAlertRepository repository;

    @Transactional
    public PriceAlertDto createAlert(CreateAlertRequestDto request) {
        PriceAlert alert = PriceAlert.builder()
            .userId(request.userId())
            .chatId(request.chatId())
            .coinId(request.coinId())
            .targetPrice(request.targetPrice())
            .direction(request.direction())
            .currency(request.currency())
            .build();

        PriceAlert saved = repository.save(alert);
        log.info("Alert created: {} {} {} (id={})", saved.getCoinId(), saved.getDirection(), saved.getTargetPrice(), saved.getId());
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<PriceAlertDto> getAlertsByUserId(String userId) {
        return repository.findByUserIdAndActiveTrue(userId).stream()
            .map(this::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<PriceAlert> getAllActiveAlerts() {
        return repository.findByActiveTrue();
    }

    @Transactional
    public boolean deactivateAlert(String alertId) {
        return repository.findById(alertId).filter(PriceAlert::isActive).map(alert -> {
            alert.setActive(false);
            alert.setTriggeredAt(Instant.now());
            repository.save(alert);
            return true;
        }).orElse(false);
    }

    @Transactional
    public boolean deleteAlert(String alertId, String userId) {
        return repository.findById(alertId)
            .filter(alert -> alert.getUserId().equals(userId))
            .map(alert -> {
                repository.delete(alert);
                return true;
            }).orElse(false);
    }

    private PriceAlertDto toDto(PriceAlert alert) {
        return PriceAlertDto.builder()
            .id(alert.getId())
            .userId(alert.getUserId())
            .coinId(alert.getCoinId())
            .targetPrice(alert.getTargetPrice())
            .direction(alert.getDirection().name())
            .currency(alert.getCurrency())
            .active(alert.isActive())
            .createdAt(alert.getCreatedAt())
            .build();
    }
}
