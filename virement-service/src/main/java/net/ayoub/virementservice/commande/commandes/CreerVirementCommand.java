package net.ayoub.virementservice.commande.commandes;

import net.ayoub.virementservice.enums.TypeVirement;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.math.BigDecimal;
import java.time.Instant;

public record CreerVirementCommand(
        @TargetAggregateIdentifier String id,
        String beneficiaireId,
        String ribCompteDebite,
        BigDecimal montant,
        String description,
        Instant date,
        TypeVirement type
) {
}
