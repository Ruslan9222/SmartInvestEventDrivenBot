package by.ruslan.radzevich.tgbotservice.config;

import by.ruslan.radzevich.tgbotservice.client.CryptoServiceClient;
import by.ruslan.radzevich.tgbotservice.client.MarketDataClient;
import by.ruslan.radzevich.tgbotservice.client.UserHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
public class HttpClientsConfig {

    @Bean
    public CryptoServiceClient coreServiceClient(
        @Value("${core-service.url}") String baseUrl) {
        return createClient(baseUrl, CryptoServiceClient.class);
    }

    @Bean
    public MarketDataClient marketDataClient(
        @Value("${market-data-service.url}") String baseUrl) {
        return createClient(baseUrl, MarketDataClient.class);
    }

    @Bean
    public UserHttpClient userHttpClient(
        @Value("${user-service.url}") String baseUrl) {
        return createClient(baseUrl, UserHttpClient.class);
    }

    private <T> T createClient(String baseUrl, Class<T> clientClass) {
        RestClient restClient = RestClient.builder()
            .baseUrl(baseUrl)
            .build();
        RestClientAdapter adapter = RestClientAdapter.create(restClient);
        HttpServiceProxyFactory factory = HttpServiceProxyFactory.builderFor(adapter).build();
        return factory.createClient(clientClass);
    }
}
