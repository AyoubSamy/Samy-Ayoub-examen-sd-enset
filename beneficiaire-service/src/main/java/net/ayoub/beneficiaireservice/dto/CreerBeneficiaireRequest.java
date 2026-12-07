package net.ayoub.beneficiaireservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import net.ayoub.beneficiaireservice.enums.TypePersonne;

public record CreerBeneficiaireRequest(
        @Schema(example = "Test") String nom,
        @Schema(example = "POC") String prenom,
        @Schema(example = "001234567890123456789012", pattern = "^[0-9]{24}$") String rib,
        @Schema(example = "PHYSIQUE") TypePersonne type
) {
}
