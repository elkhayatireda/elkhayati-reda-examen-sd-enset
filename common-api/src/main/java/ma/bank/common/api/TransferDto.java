package ma.bank.common.api;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record TransferDto(UUID id, UUID beneficiaryId, String debitAccountRib, BigDecimal amount,
                          String description, LocalDateTime date, TransferType type, TransferStatus status) { }
