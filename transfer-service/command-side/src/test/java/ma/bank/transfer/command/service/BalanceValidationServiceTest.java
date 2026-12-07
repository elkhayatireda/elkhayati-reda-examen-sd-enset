package ma.bank.transfer.command.service;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class BalanceValidationServiceTest {
    private final BalanceValidationService service = new BalanceValidationService();
    @Test void acceptsAmountCoveredBySimulatedBalance() { assertDoesNotThrow(() -> service.verify("123456789012345678901276",new BigDecimal("9999.99"))); }
    @Test void rejectsAmountAboveSimulatedBalance() { assertThrows(IllegalArgumentException.class,() -> service.verify("123456789012345678901276",new BigDecimal("10000.01"))); }
}
