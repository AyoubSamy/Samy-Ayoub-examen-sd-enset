package net.ayoub.virementservice.commande.commandes;

import net.ayoub.virementservice.enums.EtatVirement;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record ChangerEtatVirementCommand(@TargetAggregateIdentifier String id, EtatVirement etat) {
}
