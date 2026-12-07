package ma.bank.beneficiary.query.api;

import ma.bank.common.api.BeneficiaryDto;
import ma.bank.common.api.query.FindBeneficiaryQuery;
import ma.bank.common.api.query.ListBeneficiariesQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/beneficiaries")
public class BeneficiaryQueryController {
    private final QueryGateway queryGateway;

    public BeneficiaryQueryController(QueryGateway queryGateway) { this.queryGateway = queryGateway; }

    @GetMapping("/{id}")
    public CompletableFuture<BeneficiaryDto> find(@PathVariable UUID id) {
        return queryGateway.query(new FindBeneficiaryQuery(id), ResponseTypes.instanceOf(BeneficiaryDto.class));
    }

    @GetMapping
    public CompletableFuture<List<BeneficiaryDto>> findAll() {
        return queryGateway.query(new ListBeneficiariesQuery(), ResponseTypes.multipleInstancesOf(BeneficiaryDto.class));
    }
}
