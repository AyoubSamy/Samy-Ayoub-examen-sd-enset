package net.ayoub.virementservice.commande.events;

import net.ayoub.virementservice.enums.EtatVirement;

public record EtatVirementChangeEvent(String id, EtatVirement etat) {
}
