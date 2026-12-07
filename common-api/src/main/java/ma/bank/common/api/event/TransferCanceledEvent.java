package ma.bank.common.api.event;

import java.time.LocalDateTime;
import java.util.UUID;

public record TransferCanceledEvent(UUID id, LocalDateTime canceledAt) { }
