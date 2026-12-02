package by.ruslan.radzevich.marketdataservice.config;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Value("${coingecko.api.base-url}") private String baseUrl;
    @Value("${coingecko.api.connect-timeout:5000}") private int connectTimeout;
    @Value("${coingecko.api.read-timeout:10000}") private int readTimeout;

    @Bean
    public RestClient coinGeckoRestClient() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(connectTimeout));
        factory.setReadTimeout(Duration.ofMillis(readTimeout));
        return RestClient.builder().baseUrl(baseUrl).requestFactory(factory)
                .defaultHeader("Accept", "application/json").build();
    }
}
