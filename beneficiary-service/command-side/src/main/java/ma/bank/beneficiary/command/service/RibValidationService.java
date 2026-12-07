package ma.bank.beneficiary.command.service;

import org.springframework.stereotype.Service;

import java.math.BigInteger;

@Service
public class RibValidationService {
    public boolean isValid(String rib) {
        if (rib == null || !rib.matches("\\d{24}")) return false;
        return simulateRibValidationRest(rib);
    }

    // POC : simule la réponse du service REST de validation RIB.
    private boolean simulateRibValidationRest(String rib) {
        BigInteger base = new BigInteger(rib.substring(0, 22));
        int expectedKey = 97 - base.mod(BigInteger.valueOf(97)).intValue();
        if (expectedKey == 97) expectedKey = 0;
        int suppliedKey = Integer.parseInt(rib.substring(22));
        return suppliedKey == expectedKey;
    }
}
