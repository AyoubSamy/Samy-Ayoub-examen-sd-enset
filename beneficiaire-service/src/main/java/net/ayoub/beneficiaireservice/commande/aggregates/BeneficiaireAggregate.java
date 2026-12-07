package net.ayoub.beneficiaireservice.commande.aggregates;

import net.ayoub.beneficiaireservice.commande.commandes.CreerBeneficiaireCommand;
import net.ayoub.beneficiaireservice.commande.events.BeneficiaireCreeEvent;
import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class BeneficiaireAggregate {

    @AggregateIdentifier
    private String id;

    protected BeneficiaireAggregate() {
    }

    @CommandHandler
    public BeneficiaireAggregate(CreerBeneficiaireCommand commande) {
        if (!contientDuTexte(commande.nom()) || !contientDuTexte(commande.prenom()) || commande.type() == null) {
            String message = "Le nom, le prénom et le type de personne sont obligatoires.";
            throw new CommandExecutionException(message, null, message);
        }
        if (!verifierRib(commande.rib())) {
            String message = "Le RIB doit contenir exactement 24 chiffres.";
            throw new CommandExecutionException(message, null, message);
        }

        AggregateLifecycle.apply(new BeneficiaireCreeEvent(
                commande.id(), commande.nom(), commande.prenom(), commande.rib(), commande.type()));
    }

    @EventSourcingHandler
    public void on(BeneficiaireCreeEvent evenement) {
        id = evenement.id();
    }

    private boolean contientDuTexte(String valeur) {
        return valeur != null && !valeur.isBlank();
    }

    // Simule la réponse du service REST de validation du RIB pour le POC.
    private boolean verifierRib(String rib) {
        return rib != null && rib.matches("[0-9]{24}");
    }
}
