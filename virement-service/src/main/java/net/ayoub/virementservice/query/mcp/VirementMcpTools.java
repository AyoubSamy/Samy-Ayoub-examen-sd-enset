package net.ayoub.virementservice.query.mcp;

import net.ayoub.virementservice.query.entities.Virement;
import net.ayoub.virementservice.query.queries.ListerVirementsQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.stream.Collectors;

@Component
public class VirementMcpTools {

    private final QueryGateway queryGateway;

    public VirementMcpTools(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @McpTool(name = "lister_virements", description = "Consulter les virements avec leur identifiant, bénéficiaire, montant, date, type et état.")
    public String lister() {
        Virement[] resultat = queryGateway.query(new ListerVirementsQuery(),
                ResponseTypes.instanceOf(Virement[].class)).join();
        if (resultat.length == 0) {
            return "La liste est vide.";
        }
        return Arrays.stream(resultat)
                .map(virement -> "%s | bénéficiaire %s | %s DH | %s | %s | %s".formatted(
                        virement.getId(), virement.getBeneficiaireId(), virement.getMontant().toPlainString(),
                        virement.getDate(), virement.getType(), virement.getEtat()))
                .collect(Collectors.joining("\n"));
    }
}
