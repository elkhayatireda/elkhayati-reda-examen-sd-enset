package ma.bank.transfer.command.service;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
public class BalanceValidationService {
    public void verify(String rib, BigDecimal amount) {
        if (rib == null || rib.isBlank() || amount == null || !simulateBalanceService(rib, amount))
            throw new IllegalArgumentException("Le solde du compte source est insuffisant.");
    }

    // POC : simule l'appel REST au service qui fournit le solde du compte.
    private boolean simulateBalanceService(String rib, BigDecimal amount) {
        BigDecimal simulatedBalance = new BigDecimal("10000.00");
        return simulatedBalance.compareTo(amount) >= 0;
    }
}
