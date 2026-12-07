package ma.bank.beneficiary.command.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ma.bank.beneficiary.command.service.BeneficiaryCommandService;
import ma.bank.common.api.PersonType;
import ma.bank.common.api.command.CreateBeneficiaryCommand;
import ma.bank.common.api.command.UpdateBeneficiaryCommand;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/beneficiaries")
public class BeneficiaryCommandController {
    private final BeneficiaryCommandService service;

    public BeneficiaryCommandController(BeneficiaryCommandService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public CompletableFuture<UUID> create(@Valid @RequestBody BeneficiaryRequest request) {
        UUID id = UUID.randomUUID();
        return service.create(new CreateBeneficiaryCommand(id, request.firstName(), request.lastName(), request.rib(), request.personType()));
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public CompletableFuture<Void> update(@PathVariable UUID id, @Valid @RequestBody BeneficiaryRequest request) {
        return service.update(new UpdateBeneficiaryCommand(id, request.firstName(), request.lastName(), request.rib(), request.personType()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public CompletableFuture<Void> delete(@PathVariable UUID id) { return service.delete(id); }

    public record BeneficiaryRequest(@NotBlank String firstName, @NotBlank String lastName,
                                     @NotBlank String rib, @NotNull PersonType personType) { }
}
