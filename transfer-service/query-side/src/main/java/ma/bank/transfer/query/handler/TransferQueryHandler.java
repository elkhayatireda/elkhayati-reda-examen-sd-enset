package ma.bank.transfer.query.handler;

import ma.bank.common.api.TransferDto;
import ma.bank.common.api.query.FindTransferQuery;
import ma.bank.common.api.query.ListTransfersQuery;
import ma.bank.transfer.query.repository.TransferRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class TransferQueryHandler {
    private final TransferRepository repository;
    public TransferQueryHandler(TransferRepository repository) { this.repository = repository; }
    @QueryHandler public TransferDto handle(FindTransferQuery q) {
        return repository.findById(q.id()).map(p -> p.toDto()).orElseThrow(() -> new IllegalArgumentException("Virement introuvable: " + q.id()));
    }
    @QueryHandler public List<TransferDto> handle(ListTransfersQuery q) { return repository.findAll().stream().map(p -> p.toDto()).toList(); }
}
