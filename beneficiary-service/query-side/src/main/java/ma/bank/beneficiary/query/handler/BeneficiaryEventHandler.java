package ma.bank.beneficiary.query.handler;

import ma.bank.beneficiary.query.model.BeneficiaryProjection;
import ma.bank.beneficiary.query.repository.BeneficiaryRepository;
import ma.bank.common.api.event.BeneficiaryCreatedEvent;
import ma.bank.common.api.event.BeneficiaryDeletedEvent;
import ma.bank.common.api.event.BeneficiaryUpdatedEvent;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class BeneficiaryEventHandler {
    private final BeneficiaryRepository repository;

    public BeneficiaryEventHandler(BeneficiaryRepository repository) { this.repository = repository; }

    @EventHandler
    @Transactional
    public void on(BeneficiaryCreatedEvent event) {
        repository.save(new BeneficiaryProjection(event.id(), event.firstName(), event.lastName(), event.rib(), event.personType()));
    }

    @EventHandler
    @Transactional
    public void on(BeneficiaryUpdatedEvent event) {
        repository.save(new BeneficiaryProjection(event.id(), event.firstName(), event.lastName(), event.rib(), event.personType()));
    }

    @EventHandler
    @Transactional
    public void on(BeneficiaryDeletedEvent event) { repository.deleteById(event.id()); }
}
