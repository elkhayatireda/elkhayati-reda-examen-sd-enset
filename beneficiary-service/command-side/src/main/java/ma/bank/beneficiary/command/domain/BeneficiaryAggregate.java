package ma.bank.beneficiary.command.domain;

import ma.bank.common.api.command.CreateBeneficiaryCommand;
import ma.bank.common.api.command.DeleteBeneficiaryCommand;
import ma.bank.common.api.command.UpdateBeneficiaryCommand;
import ma.bank.common.api.event.BeneficiaryCreatedEvent;
import ma.bank.common.api.event.BeneficiaryDeletedEvent;
import ma.bank.common.api.event.BeneficiaryUpdatedEvent;
import ma.bank.common.api.PersonType;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateNotFoundException;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.util.UUID;

@Aggregate
public class BeneficiaryAggregate {
    @AggregateIdentifier
    private UUID id;
    private boolean deleted;
    private String firstName;
    private String lastName;
    private String rib;
    private PersonType personType;

    protected BeneficiaryAggregate() { }

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand command) {
        requireValid(command.firstName(), command.lastName(), command.rib(), command.personType());
        AggregateLifecycle.apply(new BeneficiaryCreatedEvent(command.id(), command.firstName().trim(),
                command.lastName().trim(), command.rib(), command.personType()));
    }

    @CommandHandler
    public void handle(UpdateBeneficiaryCommand command) {
        ensureActive();
        requireValid(command.firstName(), command.lastName(), command.rib(), command.personType());
        AggregateLifecycle.apply(new BeneficiaryUpdatedEvent(id, command.firstName().trim(),
                command.lastName().trim(), command.rib(), command.personType()));
    }

    @CommandHandler
    public void handle(DeleteBeneficiaryCommand command) {
        ensureActive();
        AggregateLifecycle.apply(new BeneficiaryDeletedEvent(id));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent event) {
        id = event.id();
        deleted = false;
        firstName = event.firstName();
        lastName = event.lastName();
        rib = event.rib();
        personType = event.personType();
    }

    @EventSourcingHandler
    public void on(BeneficiaryUpdatedEvent event) {
        firstName = event.firstName();
        lastName = event.lastName();
        rib = event.rib();
        personType = event.personType();
    }

    @EventSourcingHandler
    public void on(BeneficiaryDeletedEvent event) { deleted = true; }

    private void ensureActive() {
        if (deleted) throw new IllegalStateException("Le bénéficiaire est supprimé.");
    }

    private static void requireValid(String firstName, String lastName, String rib, PersonType personType) {
        if (firstName == null || firstName.isBlank()) throw new IllegalArgumentException("Le prénom est obligatoire.");
        if (lastName == null || lastName.isBlank()) throw new IllegalArgumentException("Le nom est obligatoire.");
        if (rib == null || !rib.matches("\\d{24}")) throw new IllegalArgumentException("Le RIB doit contenir 24 chiffres.");
        if (personType == null) throw new IllegalArgumentException("Le type de personne est obligatoire.");
    }
}
