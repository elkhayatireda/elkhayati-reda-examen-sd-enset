package ma.bank.transfer.query.handler;

import ma.bank.common.api.TransferStatus;
import ma.bank.common.api.event.*;
import ma.bank.transfer.query.model.TransferProjection;
import ma.bank.transfer.query.repository.TransferRepository;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class TransferEventHandler {
    private final TransferRepository repository;
    public TransferEventHandler(TransferRepository repository) { this.repository = repository; }
    @EventHandler @Transactional public void on(TransferCreatedEvent e) { repository.save(TransferProjection.from(e)); }
    @EventHandler @Transactional public void on(TransferExecutedEvent e) { update(e.id(), TransferStatus.EXECUTED); }
    @EventHandler @Transactional public void on(TransferRejectedEvent e) { update(e.id(), TransferStatus.REJECTED); }
    @EventHandler @Transactional public void on(TransferCanceledEvent e) { update(e.id(), TransferStatus.CANCELED); }
    private void update(java.util.UUID id, TransferStatus status) {
        TransferProjection projection = repository.findById(id).orElseThrow(() -> new IllegalStateException("Virement introuvable: " + id));
        projection.setStatus(status);
        repository.save(projection);
    }
}
