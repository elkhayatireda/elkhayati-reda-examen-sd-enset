package ma.bank.beneficiary.command.service;

import ma.bank.common.api.PersonType;
import ma.bank.common.api.command.CreateBeneficiaryCommand;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.junit.jupiter.api.Test;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BeneficiaryCommandServiceTest {
    @Test
    void invalidRibNeverReachesCommandGateway() {
        CommandGateway gateway = mock(CommandGateway.class);
        BeneficiaryCommandService service = new BeneficiaryCommandService(gateway, new RibValidationService());
        CreateBeneficiaryCommand command = new CreateBeneficiaryCommand(UUID.randomUUID(), "Sara", "Amrani", "123456", PersonType.PHYSICAL);

        assertThrows(IllegalArgumentException.class, () -> service.create(command));
        verifyNoInteractions(gateway);
    }

    @Test
    void validRibIsSentToCommandGateway() {
        CommandGateway gateway = mock(CommandGateway.class);
        UUID id = UUID.randomUUID();
        CreateBeneficiaryCommand command = new CreateBeneficiaryCommand(id, "Sara", "Amrani", "123456789012345678901276", PersonType.PHYSICAL);
        when(gateway.send(command)).thenReturn(CompletableFuture.completedFuture(id));
        BeneficiaryCommandService service = new BeneficiaryCommandService(gateway, new RibValidationService());

        assertEquals(id, service.create(command).join());
        verify(gateway).send(command);
    }
}
