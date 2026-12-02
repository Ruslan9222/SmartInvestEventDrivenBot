package by.ruslan.radzevich.marketdataservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("CryptoHelper Service API")
                        .version("1.0.0")
                        .description("Cryptocurrency prices, market data and alerts"));
    }
}
