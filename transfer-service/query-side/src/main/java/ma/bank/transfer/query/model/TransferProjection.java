package ma.bank.transfer.query.model;

import jakarta.persistence.*;
import ma.bank.common.api.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import ma.bank.common.api.event.TransferCreatedEvent;

@Entity @Table(name="transfers")
public class TransferProjection {
    @Id private UUID id;
    private UUID beneficiaryId;
    private String debitAccountRib;
    private BigDecimal amount;
    private String description;
    private LocalDateTime date;
    @Enumerated(EnumType.STRING) private TransferType type;
    @Enumerated(EnumType.STRING) private TransferStatus status;
    protected TransferProjection() { }
    public TransferProjection(UUID id, UUID beneficiaryId, String debitAccountRib, BigDecimal amount, String description, LocalDateTime date, TransferType type, TransferStatus status) {
        this.id=id; this.beneficiaryId=beneficiaryId; this.debitAccountRib=debitAccountRib; this.amount=amount; this.description=description; this.date=date; this.type=type; this.status=status;
    }
    public static TransferProjection from(TransferCreatedEvent e) { return new TransferProjection(e.id(),e.beneficiaryId(),e.debitAccountRib(),e.amount(),e.description(),e.date(),e.type(),e.status()); }
    public TransferDto toDto() { return new TransferDto(id,beneficiaryId,debitAccountRib,amount,description,date,type,status); }
    public void setStatus(TransferStatus status) { this.status=status; }
}
