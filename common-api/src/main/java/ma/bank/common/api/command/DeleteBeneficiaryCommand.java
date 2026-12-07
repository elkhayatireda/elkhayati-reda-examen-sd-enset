package ma.bank.common.api.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.util.UUID;

public record DeleteBeneficiaryCommand(@TargetAggregateIdentifier UUID id) { }
