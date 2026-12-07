package net.ayoub.beneficiaireservice.commande.commandes;

import net.ayoub.beneficiaireservice.enums.TypePersonne;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record CreerBeneficiaireCommand(
        @TargetAggregateIdentifier String id,
        String nom,
        String prenom,
        String rib,
        TypePersonne type
) {
}
