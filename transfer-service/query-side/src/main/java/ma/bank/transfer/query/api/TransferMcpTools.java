package ma.bank.transfer.query.api;

import ma.bank.common.api.TransferDto;
import ma.bank.common.api.query.FindTransferQuery;
import ma.bank.common.api.query.ListTransfersQuery;
import ma.bank.transfer.query.handler.TransferQueryHandler;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.UUID;

@Component
public class TransferMcpTools {
    private final TransferQueryHandler queries;
    public TransferMcpTools(TransferQueryHandler queries) { this.queries = queries; }
    @McpTool(name="get_transfer", description="Consulter un virement par son identifiant")
    public TransferDto get(@McpToolParam(description="Identifiant UUID du virement") String id) {
        return queries.handle(new FindTransferQuery(UUID.fromString(id)));
    }
    @McpTool(name="list_transfers", description="Lister les virements enregistrés")
    public List<TransferDto> list() { return queries.handle(new ListTransfersQuery()); }
}
