package ma.bank.transfer.command.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import ma.bank.common.api.TransferType;
import ma.bank.common.api.command.CreateTransferCommand;
import ma.bank.transfer.command.service.TransferCommandService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/transfers")
public class TransferCommandController {
    private final TransferCommandService service;
    public TransferCommandController(TransferCommandService service) { this.service = service; }
    @PostMapping @ResponseStatus(HttpStatus.ACCEPTED)
    public CompletableFuture<UUID> create(@Valid @RequestBody TransferRequest request) {
        return service.create(new CreateTransferCommand(UUID.randomUUID(), request.beneficiaryId(), request.debitAccountRib(), request.amount(), request.description(), request.date(), request.type()));
    }
    @PatchMapping("/{id}/execute") @ResponseStatus(HttpStatus.ACCEPTED)
    public CompletableFuture<Void> execute(@PathVariable UUID id) { return service.execute(id); }
    @PatchMapping("/{id}/reject") @ResponseStatus(HttpStatus.ACCEPTED)
    public CompletableFuture<Void> reject(@PathVariable UUID id, @RequestBody RejectRequest request) { return service.reject(id, request.reason()); }
    @PatchMapping("/{id}/cancel") @ResponseStatus(HttpStatus.ACCEPTED)
    public CompletableFuture<Void> cancel(@PathVariable UUID id) { return service.cancel(id); }
    public record TransferRequest(@NotNull UUID beneficiaryId, @NotBlank String debitAccountRib,
                                  @NotNull @DecimalMin(value="100.0", inclusive=false) BigDecimal amount,
                                  String description, LocalDateTime date, @NotNull TransferType type) { }
    public record RejectRequest(@NotBlank String reason) { }
}
