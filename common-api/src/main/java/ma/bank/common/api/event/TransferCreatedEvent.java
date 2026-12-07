package ma.bank.common.api.event;

import ma.bank.common.api.TransferStatus;
import ma.bank.common.api.TransferType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record TransferCreatedEvent(UUID id, UUID beneficiaryId, String debitAccountRib, BigDecimal amount,
                                   String description, LocalDateTime date, TransferType type, TransferStatus status) { }
