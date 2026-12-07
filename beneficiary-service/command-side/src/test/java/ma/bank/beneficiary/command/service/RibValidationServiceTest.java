package ma.bank.beneficiary.command.service;

import org.junit.jupiter.api.Test;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.*;

class RibValidationServiceTest {
    private final RibValidationService service = new RibValidationService();

    @Test
    void acceptsAValidRibAccordingToSimulatedRestValidation() {
        String base = "1234567890123456789012";
        int key = 97 - new BigInteger(base).mod(BigInteger.valueOf(97)).intValue();
        if (key == 97) key = 0;
        assertTrue(service.isValid(base + "%02d".formatted(key)));
    }

    @Test
    void rejectsWrongKey() {
        assertFalse(service.isValid("123456789012345678901201"));
    }

    @Test
    void rejectsWrongLengthAndNonNumericRib() {
        assertFalse(service.isValid("123456"));
        assertFalse(service.isValid("1234567890123456789012AB"));
    }
}
