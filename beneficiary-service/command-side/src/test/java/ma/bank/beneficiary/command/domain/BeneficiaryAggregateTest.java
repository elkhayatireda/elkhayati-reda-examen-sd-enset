package ma.bank.beneficiary.command.domain;

import ma.bank.common.api.PersonType;
import ma.bank.common.api.command.CreateBeneficiaryCommand;
import ma.bank.common.api.command.DeleteBeneficiaryCommand;
import ma.bank.common.api.command.UpdateBeneficiaryCommand;
import ma.bank.common.api.event.BeneficiaryCreatedEvent;
import ma.bank.common.api.event.BeneficiaryDeletedEvent;
import ma.bank.common.api.event.BeneficiaryUpdatedEvent;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

class BeneficiaryAggregateTest {
    private AggregateTestFixture<BeneficiaryAggregate> fixture;
    private final UUID id = UUID.fromString("8d83af05-9a0d-4b50-a32f-7efdb7541f9d");
    private final String rib = "123456789012345678901200";

    @BeforeEach
    void setUp() { fixture = new AggregateTestFixture<>(BeneficiaryAggregate.class); }

    @Test
    void createBeneficiaryEmitsCreatedEvent() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(id, "  Sara ", "  Amrani ", rib, PersonType.PHYSICAL))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new BeneficiaryCreatedEvent(id, "Sara", "Amrani", rib, PersonType.PHYSICAL));
    }

    @Test
    void createBeneficiaryRejectsBlankName() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(id, " ", "Amrani", rib, PersonType.PHYSICAL))
                .expectException(IllegalArgumentException.class);
    }

    @Test
    void updateBeneficiaryEmitsUpdatedEvent() {
        fixture.given(new BeneficiaryCreatedEvent(id, "Sara", "Amrani", rib, PersonType.PHYSICAL))
                .when(new UpdateBeneficiaryCommand(id, "Lina", "Bennani", rib, PersonType.LEGAL))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new BeneficiaryUpdatedEvent(id, "Lina", "Bennani", rib, PersonType.LEGAL));
    }

    @Test
    void deleteBeneficiaryEmitsDeletedEvent() {
        fixture.given(new BeneficiaryCreatedEvent(id, "Sara", "Amrani", rib, PersonType.PHYSICAL))
                .when(new DeleteBeneficiaryCommand(id))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new BeneficiaryDeletedEvent(id));
    }
}
