package net.ayoub.virementservice.commande.events;

import net.ayoub.virementservice.enums.EtatVirement;
import net.ayoub.virementservice.enums.TypeVirement;

import java.math.BigDecimal;
import java.time.Instant;

public record VirementCreeEvent(
        String id,
        String beneficiaireId,
        String ribCompteDebite,
        BigDecimal montant,
        String description,
        Instant date,
        TypeVirement type,
        EtatVirement etat
) {
}
