package net.ayoub.virementservice.query.handlers;

import net.ayoub.virementservice.commande.events.EtatVirementChangeEvent;
import net.ayoub.virementservice.commande.events.VirementCreeEvent;
import net.ayoub.virementservice.query.entities.Virement;
import net.ayoub.virementservice.query.repository.VirementRepository;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

@Component
public class VirementEventHandler {

    private final VirementRepository repository;

    public VirementEventHandler(VirementRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(VirementCreeEvent evenement) {
        repository.save(new Virement(evenement.id(), evenement.beneficiaireId(), evenement.ribCompteDebite(),
                evenement.montant(), evenement.description(), evenement.date(), evenement.type(), evenement.etat()));
    }

    @EventHandler
    public void on(EtatVirementChangeEvent evenement) {
        Virement virement = repository.findById(evenement.id()).orElseThrow();
        virement.changerEtat(evenement.etat());
        repository.save(virement);
    }
}
