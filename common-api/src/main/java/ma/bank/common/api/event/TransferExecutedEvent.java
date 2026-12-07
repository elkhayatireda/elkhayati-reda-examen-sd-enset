package ma.bank.common.api.event;

import java.time.LocalDateTime;
import java.util.UUID;

public record TransferExecutedEvent(UUID id, LocalDateTime executedAt) { }
