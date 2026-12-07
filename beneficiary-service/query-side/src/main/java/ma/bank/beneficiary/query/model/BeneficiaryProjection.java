package ma.bank.beneficiary.query.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import ma.bank.common.api.BeneficiaryDto;
import ma.bank.common.api.PersonType;

import java.util.UUID;

@Entity
@Table(name = "beneficiaries")
public class BeneficiaryProjection {
    @Id
    private UUID id;
    private String firstName;
    private String lastName;
    private String rib;
    @Enumerated(EnumType.STRING)
    private PersonType personType;

    protected BeneficiaryProjection() { }

    public BeneficiaryProjection(UUID id, String firstName, String lastName, String rib, PersonType personType) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.rib = rib;
        this.personType = personType;
    }

    public BeneficiaryDto toDto() { return new BeneficiaryDto(id, firstName, lastName, rib, personType); }
    public UUID getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getRib() { return rib; }
    public PersonType getPersonType() { return personType; }
}
