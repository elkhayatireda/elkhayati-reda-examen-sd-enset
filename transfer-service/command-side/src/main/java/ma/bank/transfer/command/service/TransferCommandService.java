package ma.bank.transfer.command.service;

import ma.bank.common.api.command.CreateTransferCommand;
import ma.bank.common.api.command.ExecuteTransferCommand;
import ma.bank.common.api.command.RejectTransferCommand;
import ma.bank.common.api.command.CancelTransferCommand;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.stereotype.Service;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
public class TransferCommandService {
    private final CommandGateway gateway;
    private final BalanceValidationService balanceValidation;
    public TransferCommandService(CommandGateway gateway, BalanceValidationService balanceValidation) { this.gateway = gateway; this.balanceValidation = balanceValidation; }

    public CompletableFuture<UUID> create(CreateTransferCommand command) {
        if (command.amount() == null || command.amount().compareTo(new java.math.BigDecimal("100")) <= 0)
            throw new IllegalArgumentException("Le montant doit être strictement supérieur à 100 DH.");
        balanceValidation.verify(command.debitAccountRib(), command.amount());
        return gateway.send(command);
    }
    public CompletableFuture<Void> execute(UUID id) { return gateway.send(new ExecuteTransferCommand(id)); }
    public CompletableFuture<Void> reject(UUID id, String reason) { return gateway.send(new RejectTransferCommand(id, reason)); }
    public CompletableFuture<Void> cancel(UUID id) { return gateway.send(new CancelTransferCommand(id)); }
}
