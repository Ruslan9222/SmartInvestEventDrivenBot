package by.ruslan.radzevich.coreservice.alert;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PriceAlertRepository extends JpaRepository<PriceAlert, String> {
    List<PriceAlert> findByUserIdAndActiveTrue(String userId);
    List<PriceAlert> findByActiveTrue();
}
