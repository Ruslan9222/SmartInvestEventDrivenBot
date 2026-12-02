package by.ruslan.radzevich.marketdataservice.controller;

import by.ruslan.radzevich.commons.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({HttpServerErrorException.class, ResourceAccessException.class})
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public ApiResponse<Void> handleUpstreamErrors(Exception ex) {
        log.warn("CoinGecko unavailable: {}", ex.getMessage());
        return ApiResponse.error("CoinGecko API is temporarily unavailable.");
    }

    @ExceptionHandler(HttpClientErrorException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleHttpClientError(HttpClientErrorException ex) {
        if (ex instanceof HttpClientErrorException.TooManyRequests) {
            return ApiResponse.error("Rate limit exceeded. Please try again later.");
        }
        return ApiResponse.error("External API error: " + ex.getStatusCode());
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiResponse<Void> handleGeneric(Exception ex) {
        log.error("Unexpected error", ex);
        return ApiResponse.error("Internal server error");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiResponse<Void> handleNoResourceFound(NoResourceFoundException ex) {
        log.warn("Resource not found: {}", ex.getResourcePath());
        return ApiResponse.error("Resource not found: " + ex.getResourcePath());
    }




}
