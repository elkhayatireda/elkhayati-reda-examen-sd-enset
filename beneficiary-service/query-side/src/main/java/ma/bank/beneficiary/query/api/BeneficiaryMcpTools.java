package ma.bank.beneficiary.query.api;

import ma.bank.beneficiary.query.handler.BeneficiaryQueryHandler;
import ma.bank.common.api.BeneficiaryDto;
import ma.bank.common.api.query.FindBeneficiaryQuery;
import ma.bank.common.api.query.ListBeneficiariesQuery;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.UUID;

@Component
public class BeneficiaryMcpTools {
    private final BeneficiaryQueryHandler queries;
    public BeneficiaryMcpTools(BeneficiaryQueryHandler queries) { this.queries = queries; }
    @McpTool(name="get_beneficiary", description="Consulter un bénéficiaire par son identifiant")
    public BeneficiaryDto get(@McpToolParam(description="Identifiant UUID du bénéficiaire") String id) {
        return queries.handle(new FindBeneficiaryQuery(UUID.fromString(id)));
    }
    @McpTool(name="list_beneficiaries", description="Lister les bénéficiaires enregistrés")
    public List<BeneficiaryDto> list() { return queries.handle(new ListBeneficiariesQuery()); }
}
