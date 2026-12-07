package ma.bank.common.api.command;

import ma.bank.common.api.TransferType;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record CreateTransferCommand(@TargetAggregateIdentifier UUID id, UUID beneficiaryId, String debitAccountRib,
                                    BigDecimal amount, String description, LocalDateTime date, TransferType type) { }
