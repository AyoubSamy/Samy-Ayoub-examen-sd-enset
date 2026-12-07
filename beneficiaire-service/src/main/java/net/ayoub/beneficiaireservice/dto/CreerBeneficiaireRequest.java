package net.ayoub.beneficiaireservice.dto;

import net.ayoub.beneficiaireservice.enums.TypePersonne;

public record CreerBeneficiaireRequest(String nom, String prenom, String rib, TypePersonne type) {
}
