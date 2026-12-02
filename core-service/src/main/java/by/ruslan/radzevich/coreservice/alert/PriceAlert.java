package by.ruslan.radzevich.coreservice.alert;

import by.ruslan.radzevich.commons.enums.AlertDirection;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "price_alerts", indexes = {
        @Index(name = "idx_alert_active", columnList = "active"),
        @Index(name = "idx_alert_user_id", columnList = "userId"),
        @Index(name = "idx_alert_chat_id", columnList = "chatId")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PriceAlert {

    @Id
    @Builder.Default
    private String id = UUID.randomUUID().toString().substring(0, 8);

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "chat_id", nullable = false)
    private Long chatId;

    @Column(nullable = false)
    private String coinId;

    @Column(nullable = false, precision = 30, scale = 10)
    private BigDecimal targetPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AlertDirection direction;

    @Column(nullable = false, length = 10)
    @Builder.Default
    private String currency = "usd";

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;

    @Column(nullable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    private Instant triggeredAt;
}
