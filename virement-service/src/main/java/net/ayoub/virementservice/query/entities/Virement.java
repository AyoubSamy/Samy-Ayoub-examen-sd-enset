package net.ayoub.virementservice.query.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import net.ayoub.virementservice.enums.EtatVirement;
import net.ayoub.virementservice.enums.TypeVirement;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
public class Virement {

    @Id
    private String id;
    private String beneficiaireId;
    private String ribCompteDebite;

    @Column(columnDefinition = "DECFLOAT")
    private BigDecimal montant;

    private String description;
    private Instant date;

    @Enumerated(EnumType.STRING)
    private TypeVirement type;

    @Enumerated(EnumType.STRING)
    private EtatVirement etat;

    protected Virement() {
    }

    public Virement(String id, String beneficiaireId, String ribCompteDebite, BigDecimal montant, String description,
                    Instant date, TypeVirement type, EtatVirement etat) {
        this.id = id;
        this.beneficiaireId = beneficiaireId;
        this.ribCompteDebite = ribCompteDebite;
        this.montant = montant;
        this.description = description;
        this.date = date;
        this.type = type;
        this.etat = etat;
    }

    public String getId() {
        return id;
    }

    public String getBeneficiaireId() {
        return beneficiaireId;
    }

    public String getRibCompteDebite() {
        return ribCompteDebite;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public String getDescription() {
        return description;
    }

    public Instant getDate() {
        return date;
    }

    public TypeVirement getType() {
        return type;
    }

    public EtatVirement getEtat() {
        return etat;
    }

    public void changerEtat(EtatVirement etat) {
        this.etat = etat;
    }
}
