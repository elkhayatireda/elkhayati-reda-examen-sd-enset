package ma.bank.transfer.command.domain;

import ma.bank.common.api.*;
import ma.bank.common.api.command.*;
import ma.bank.common.api.event.*;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.axonframework.test.matchers.Matchers.*;

class TransferAggregateTest {
    private AggregateTestFixture<TransferAggregate> fixture;
    private UUID id, beneficiaryId;
    private final LocalDateTime date = LocalDateTime.parse("2026-12-07T10:00:00");
    private final String rib = "123456789012345678901276";
    @BeforeEach void setup() { fixture=new AggregateTestFixture<>(TransferAggregate.class); id=UUID.randomUUID(); beneficiaryId=UUID.randomUUID(); }
    private CreateTransferCommand create() { return new CreateTransferCommand(id,beneficiaryId,rib,new BigDecimal("500"),"Loyer",date,TransferType.NORMAL); }
    private TransferCreatedEvent created() { return new TransferCreatedEvent(id,beneficiaryId,rib,new BigDecimal("500"),"Loyer",date,TransferType.NORMAL,TransferStatus.PENDING); }

    @Test void createStartsPending() { fixture.givenNoPriorActivity().when(create()).expectEvents(created()); }
    @Test void rejectAmountAtOrBelow100() {
        CreateTransferCommand invalid = new CreateTransferCommand(id,beneficiaryId,rib,new BigDecimal("100"),"test",date,TransferType.NORMAL);
        fixture.givenNoPriorActivity().when(invalid).expectException(IllegalArgumentException.class);
    }
    @Test void pendingTransferCanExecute() {
        fixture.given(created()).when(new ExecuteTransferCommand(id)).expectSuccessfulHandlerExecution()
                .expectEventsMatching(payloadsMatching(exactSequenceOf(matches(event -> event instanceof TransferExecutedEvent), andNoMore())));
    }
    @Test void pendingTransferCanReject() {
        fixture.given(created()).when(new RejectTransferCommand(id,"Compte bloqué")).expectSuccessfulHandlerExecution()
                .expectEventsMatching(payloadsMatching(exactSequenceOf(matches(event -> event instanceof TransferRejectedEvent), andNoMore())));
    }
    @Test void pendingTransferCanCancel() {
        fixture.given(created()).when(new CancelTransferCommand(id)).expectSuccessfulHandlerExecution()
                .expectEventsMatching(payloadsMatching(exactSequenceOf(matches(event -> event instanceof TransferCanceledEvent), andNoMore())));
    }
    @Test void executedTransferCannotBeCanceled() {
        fixture.given(created(), new TransferExecutedEvent(id,date)).when(new CancelTransferCommand(id)).expectException(IllegalStateException.class);
    }
    @Test void rejectedTransferCannotBeExecuted() {
        fixture.given(created(), new TransferRejectedEvent(id,"Refusé",date)).when(new ExecuteTransferCommand(id)).expectException(IllegalStateException.class);
    }
}
