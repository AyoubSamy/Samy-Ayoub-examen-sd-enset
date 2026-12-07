package net.ayoub.beneficiaireservice.query.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import net.ayoub.beneficiaireservice.enums.TypePersonne;

@Entity
public class Beneficiaire {

    @Id
    private String id;
    private String nom;
    private String prenom;
    private String rib;

    @Enumerated(EnumType.STRING)
    private TypePersonne type;

    protected Beneficiaire() {
    }

    public Beneficiaire(String id, String nom, String prenom, String rib, TypePersonne type) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.rib = rib;
        this.type = type;
    }

    public String getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getRib() {
        return rib;
    }

    public TypePersonne getType() {
        return type;
    }
}
