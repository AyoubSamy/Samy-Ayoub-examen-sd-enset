package net.ayoub.virementservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import net.ayoub.virementservice.enums.TypeVirement;

import java.math.BigDecimal;

public record CreerVirementRequest(
        @Schema(description = "Identifiant du bénéficiaire à créditer") String beneficiaireId,
        @Schema(example = "001234567890123456789012") String ribCompteDebite,
        @Schema(example = "250.50", description = "Montant en DH, strictement supérieur à 100") BigDecimal montant,
        @Schema(example = "Virement de test") String description,
        @Schema(example = "NORMAL") TypeVirement type
) {
}
