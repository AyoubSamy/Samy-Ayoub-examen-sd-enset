package net.ayoub.virementservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import net.ayoub.virementservice.enums.EtatVirement;

public record ChangerEtatVirementRequest(@Schema(example = "EXECUTED") EtatVirement etat) {
}
