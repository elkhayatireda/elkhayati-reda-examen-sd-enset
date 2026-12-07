package ma.bank.common.api.event;

import ma.bank.common.api.PersonType;

import java.util.UUID;

public record BeneficiaryUpdatedEvent(UUID id, String firstName, String lastName, String rib, PersonType personType) { }
