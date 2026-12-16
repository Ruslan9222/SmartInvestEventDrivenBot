package by.ruslan.radzevich.marketdataservice.controller;

import by.ruslan.radzevich.commons.dto.ApiResponseDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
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
    public ApiResponseDto<Void> handleUpstreamErrors(Exception ex) {
        log.warn("CoinGecko unavailable: {}", ex.getMessage());
        return ApiResponseDto.error("CoinGecko API is temporarily unavailable.");
    }

    @ExceptionHandler(HttpClientErrorException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponseDto<Void> handleHttpClientError(HttpClientErrorException ex) {
        if (ex instanceof HttpClientErrorException.TooManyRequests) {
            return ApiResponseDto.error("Rate limit exceeded. Please try again later.");
        }
        return ApiResponseDto.error("External API error: " + ex.getStatusCode());
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiResponseDto<Void> handleGeneric(Exception ex) {
        log.error("Unexpected error", ex);
        return ApiResponseDto.error("Internal server error");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiResponseDto<Void> handleNoResourceFound(NoResourceFoundException ex) {
        log.warn("Resource not found: {}", ex.getResourcePath());
        return ApiResponseDto.error("Resource not found: " + ex.getResourcePath());
    }




}
