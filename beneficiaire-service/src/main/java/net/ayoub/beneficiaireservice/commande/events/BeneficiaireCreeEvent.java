package net.ayoub.beneficiaireservice.commande.events;

import net.ayoub.beneficiaireservice.enums.TypePersonne;

public record BeneficiaireCreeEvent(
        String id,
        String nom,
        String prenom,
        String rib,
        TypePersonne type
) {
}
