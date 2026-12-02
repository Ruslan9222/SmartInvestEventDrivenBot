package by.ruslan.radzevich.coreservice;

import by.ruslan.radzevich.coreservice.client.MarketDataClient;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class CoreServiceApplicationTests {

    @MockitoBean
    private MarketDataClient marketDataClient;

    @Test
    void contextLoads() {
    }
}
