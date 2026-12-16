package by.ruslan.radzevich.coreservice.controller;


import by.ruslan.radzevich.commons.dto.ApiResponseDto;
import by.ruslan.radzevich.commons.dto.CreateAlertRequestDto;
import by.ruslan.radzevich.commons.dto.PriceAlertDto;
import by.ruslan.radzevich.coreservice.alert.PriceAlertService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/alerts")
@RequiredArgsConstructor
@Tag(name = "Price Alerts")
public class AlertController {

    private final PriceAlertService priceAlertService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponseDto<PriceAlertDto> createAlert(@Valid @RequestBody CreateAlertRequestDto request) {
        return ApiResponseDto.ok(priceAlertService.createAlert(request));
    }

    @GetMapping
    public ApiResponseDto<List<PriceAlertDto>> getAlerts(@RequestParam String userId) {
        return ApiResponseDto.ok(priceAlertService.getAlertsByUserId(userId));
    }

    @DeleteMapping("/{alertId}")
    public ResponseEntity<ApiResponseDto<Void>> deleteAlert(
        @PathVariable String alertId,
        @RequestParam String userId) {
        boolean deleted = priceAlertService.deleteAlert(alertId, userId);
        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponseDto.error("Alert not found or not owned by user"));
        }
        return ResponseEntity.ok(ApiResponseDto.ok(null));
    }
}

