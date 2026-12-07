package ma.bank.transfer.command.domain;

import ma.bank.common.api.TransferStatus;
import ma.bank.common.api.command.*;
import ma.bank.common.api.event.*;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.time.LocalDateTime;
import java.util.UUID;

@Aggregate
public class TransferAggregate {
    @AggregateIdentifier private UUID id;
    private TransferStatus status;

    protected TransferAggregate() { }

    @CommandHandler
    public TransferAggregate(CreateTransferCommand command) {
        if (command.amount() == null || command.amount().compareTo(new java.math.BigDecimal("100")) <= 0)
            throw new IllegalArgumentException("Le montant doit être strictement supérieur à 100 DH.");
        if (command.beneficiaryId() == null || command.debitAccountRib() == null || command.debitAccountRib().isBlank())
            throw new IllegalArgumentException("Le bénéficiaire et le RIB du compte débité sont obligatoires.");
        if (command.type() == null) throw new IllegalArgumentException("Le type de virement est obligatoire.");
        AggregateLifecycle.apply(new TransferCreatedEvent(command.id(), command.beneficiaryId(), command.debitAccountRib(),
                command.amount(), command.description(), command.date() == null ? LocalDateTime.now() : command.date(),
                command.type(), TransferStatus.PENDING));
    }

    @CommandHandler
    public void handle(ExecuteTransferCommand command) {
        requirePending();
        AggregateLifecycle.apply(new TransferExecutedEvent(id, LocalDateTime.now()));
    }

    @CommandHandler
    public void handle(RejectTransferCommand command) {
        requirePending();
        if (command.reason() == null || command.reason().isBlank()) throw new IllegalArgumentException("Le motif du rejet est obligatoire.");
        AggregateLifecycle.apply(new TransferRejectedEvent(id, command.reason(), LocalDateTime.now()));
    }

    @CommandHandler
    public void handle(CancelTransferCommand command) {
        requirePending();
        AggregateLifecycle.apply(new TransferCanceledEvent(id, LocalDateTime.now()));
    }

    @EventSourcingHandler
    public void on(TransferCreatedEvent event) { id = event.id(); status = event.status(); }
    @EventSourcingHandler
    public void on(TransferExecutedEvent event) { status = TransferStatus.EXECUTED; }
    @EventSourcingHandler
    public void on(TransferRejectedEvent event) { status = TransferStatus.REJECTED; }
    @EventSourcingHandler
    public void on(TransferCanceledEvent event) { status = TransferStatus.CANCELED; }

    private void requirePending() {
        if (status != TransferStatus.PENDING) throw new IllegalStateException("Seul un virement PENDING peut changer d'état.");
    }
}
