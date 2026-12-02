package by.ruslan.radzevich.coreservice.controller;


import by.ruslan.radzevich.commons.dto.ApiResponse;
import by.ruslan.radzevich.commons.dto.CreateAlertRequest;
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
    public ApiResponse<PriceAlertDto> createAlert(@Valid @RequestBody CreateAlertRequest request) {
        return ApiResponse.ok(priceAlertService.createAlert(request));
    }

    @GetMapping
    public ApiResponse<List<PriceAlertDto>> getAlerts(@RequestParam String userId) {
        return ApiResponse.ok(priceAlertService.getAlertsByUserId(userId));
    }

    @DeleteMapping("/{alertId}")
    public ResponseEntity<ApiResponse<Void>> deleteAlert(
        @PathVariable String alertId,
        @RequestParam String userId) {
        boolean deleted = priceAlertService.deleteAlert(alertId, userId);
        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("Alert not found or not owned by user"));
        }
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
}

