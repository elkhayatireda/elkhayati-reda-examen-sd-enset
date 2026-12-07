package ma.bank.beneficiary.command.service;

import ma.bank.common.api.command.CreateBeneficiaryCommand;
import ma.bank.common.api.command.DeleteBeneficiaryCommand;
import ma.bank.common.api.command.UpdateBeneficiaryCommand;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
public class BeneficiaryCommandService {
    private final CommandGateway commandGateway;
    private final RibValidationService ribValidationService;

    public BeneficiaryCommandService(CommandGateway commandGateway, RibValidationService ribValidationService) {
        this.commandGateway = commandGateway;
        this.ribValidationService = ribValidationService;
    }

    public CompletableFuture<UUID> create(CreateBeneficiaryCommand command) {
        if (!ribValidationService.isValid(command.rib())) {
            throw new IllegalArgumentException("RIB invalide.");
        }
        return commandGateway.send(command);
    }

    public CompletableFuture<Void> update(UpdateBeneficiaryCommand command) {
        if (!ribValidationService.isValid(command.rib())) {
            throw new IllegalArgumentException("RIB invalide.");
        }
        return commandGateway.send(command);
    }

    public CompletableFuture<Void> delete(UUID id) {
        return commandGateway.send(new DeleteBeneficiaryCommand(id));
    }
}
