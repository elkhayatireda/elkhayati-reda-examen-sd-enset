package ma.bank.common.api;

import java.util.UUID;

public record BeneficiaryDto(UUID id, String firstName, String lastName, String rib, PersonType personType) { }
