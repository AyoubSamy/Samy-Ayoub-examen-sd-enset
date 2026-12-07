package net.ayoub.beneficiaireservice.query.mcp;

import net.ayoub.beneficiaireservice.query.entities.Beneficiaire;
import net.ayoub.beneficiaireservice.query.queries.ListerBeneficiairesQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.stream.Collectors;

@Component
public class BeneficiaireMcpTools {

    private final QueryGateway queryGateway;

    public BeneficiaireMcpTools(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @McpTool(name = "lister_beneficiaires", description = "Consulter la liste des bénéficiaires avec leur identifiant, leur nom et leur type.")
    public String lister() {
        Beneficiaire[] resultat = queryGateway.query(new ListerBeneficiairesQuery(),
                ResponseTypes.instanceOf(Beneficiaire[].class)).join();
        if (resultat.length == 0) {
            return "La liste est vide.";
        }
        return Arrays.stream(resultat)
                .map(beneficiaire -> "%s | %s %s | %s".formatted(
                        beneficiaire.getId(), beneficiaire.getPrenom(), beneficiaire.getNom(), beneficiaire.getType()))
                .collect(Collectors.joining("\n"));
    }
}
