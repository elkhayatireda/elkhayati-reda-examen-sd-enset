package ma.bank.transfer.query.api;

import ma.bank.common.api.TransferDto;
import ma.bank.common.api.query.FindTransferQuery;
import ma.bank.common.api.query.ListTransfersQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController @RequestMapping("/api/transfers")
public class TransferQueryController {
    private final QueryGateway gateway;
    public TransferQueryController(QueryGateway gateway) { this.gateway = gateway; }
    @GetMapping("/{id}") public CompletableFuture<TransferDto> find(@PathVariable UUID id) { return gateway.query(new FindTransferQuery(id), ResponseTypes.instanceOf(TransferDto.class)); }
    @GetMapping public CompletableFuture<List<TransferDto>> list() { return gateway.query(new ListTransfersQuery(), ResponseTypes.multipleInstancesOf(TransferDto.class)); }
}
