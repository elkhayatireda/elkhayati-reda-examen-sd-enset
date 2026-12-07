package ma.bank.beneficiary.query.handler;

import ma.bank.beneficiary.query.model.BeneficiaryProjection;
import ma.bank.beneficiary.query.repository.BeneficiaryRepository;
import ma.bank.common.api.BeneficiaryDto;
import ma.bank.common.api.PersonType;
import ma.bank.common.api.event.BeneficiaryCreatedEvent;
import ma.bank.common.api.event.BeneficiaryDeletedEvent;
import ma.bank.common.api.event.BeneficiaryUpdatedEvent;
import ma.bank.common.api.query.FindBeneficiaryQuery;
import ma.bank.common.api.query.ListBeneficiariesQuery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class BeneficiaryProjectionTest {
    @Autowired BeneficiaryRepository repository;
    private BeneficiaryEventHandler eventHandler;
    private BeneficiaryQueryHandler queryHandler;
    private final UUID id = UUID.fromString("8d83af05-9a0d-4b50-a32f-7efdb7541f9d");
    private final String rib = "123456789012345678901200";

    @BeforeEach
    void setUp() {
        eventHandler = new BeneficiaryEventHandler(repository);
        queryHandler = new BeneficiaryQueryHandler(repository);
    }

    @Test
    void createdEventBuildsReadableProjection() {
        eventHandler.on(new BeneficiaryCreatedEvent(id, "Sara", "Amrani", rib, PersonType.PHYSICAL));

        BeneficiaryDto found = queryHandler.handle(new FindBeneficiaryQuery(id));
        assertEquals(new BeneficiaryDto(id, "Sara", "Amrani", rib, PersonType.PHYSICAL), found);
        assertEquals(1, queryHandler.handle(new ListBeneficiariesQuery()).size());
    }

    @Test
    void updatedEventReplacesProjection() {
        eventHandler.on(new BeneficiaryCreatedEvent(id, "Sara", "Amrani", rib, PersonType.PHYSICAL));
        eventHandler.on(new BeneficiaryUpdatedEvent(id, "Lina", "Bennani", rib, PersonType.LEGAL));

        assertEquals(PersonType.LEGAL, queryHandler.handle(new FindBeneficiaryQuery(id)).personType());
        assertEquals("Lina", queryHandler.handle(new FindBeneficiaryQuery(id)).firstName());
    }

    @Test
    void deletedEventRemovesProjection() {
        eventHandler.on(new BeneficiaryCreatedEvent(id, "Sara", "Amrani", rib, PersonType.PHYSICAL));
        eventHandler.on(new BeneficiaryDeletedEvent(id));

        assertTrue(repository.findById(id).isEmpty());
    }
}
