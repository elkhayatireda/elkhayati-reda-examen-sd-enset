package ma.bank.beneficiary.query.handler;

import ma.bank.beneficiary.query.repository.BeneficiaryRepository;
import ma.bank.common.api.BeneficiaryDto;
import ma.bank.common.api.query.FindBeneficiaryQuery;
import ma.bank.common.api.query.ListBeneficiariesQuery;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BeneficiaryQueryHandler {
    private final BeneficiaryRepository repository;

    public BeneficiaryQueryHandler(BeneficiaryRepository repository) { this.repository = repository; }

    @QueryHandler
    public BeneficiaryDto handle(FindBeneficiaryQuery query) {
        return repository.findById(query.id()).map(entity -> entity.toDto())
                .orElseThrow(() -> new BeneficiaryNotFoundException(query.id().toString()));
    }

    @QueryHandler
    public List<BeneficiaryDto> handle(ListBeneficiariesQuery query) {
        return repository.findAll().stream().map(entity -> entity.toDto()).toList();
    }
}
