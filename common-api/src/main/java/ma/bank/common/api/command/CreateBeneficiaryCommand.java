package ma.bank.common.api.command;

import ma.bank.common.api.PersonType;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.util.UUID;

public record CreateBeneficiaryCommand(
        @TargetAggregateIdentifier UUID id,
        String firstName,
        String lastName,
        String rib,
        PersonType personType) { }
