package net.ayoub.beneficiaireservice.query.handlers;

import net.ayoub.beneficiaireservice.commande.events.BeneficiaireCreeEvent;
import net.ayoub.beneficiaireservice.query.entities.Beneficiaire;
import net.ayoub.beneficiaireservice.query.repository.BeneficiaireRepository;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

@Component
public class BeneficiaireEventHandler {

    private final BeneficiaireRepository repository;

    public BeneficiaireEventHandler(BeneficiaireRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(BeneficiaireCreeEvent evenement) {
        repository.save(new Beneficiaire(
                evenement.id(), evenement.nom(), evenement.prenom(), evenement.rib(), evenement.type()));
    }
}
