package ma.bank.common.api.event;

import java.time.LocalDateTime;
import java.util.UUID;

public record TransferRejectedEvent(UUID id, String reason, LocalDateTime rejectedAt) { }
