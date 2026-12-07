package net.ayoub.virementservice.commande.aggregates;

import net.ayoub.virementservice.commande.commandes.ChangerEtatVirementCommand;
import net.ayoub.virementservice.commande.commandes.CreerVirementCommand;
import net.ayoub.virementservice.commande.commandes.RejetVirement;
import net.ayoub.virementservice.commande.events.EtatVirementChangeEvent;
import net.ayoub.virementservice.commande.events.VirementCreeEvent;
import net.ayoub.virementservice.enums.EtatVirement;
import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;

@Aggregate
public class VirementAggregate {

    private static final BigDecimal SEUIL_MONTANT = new BigDecimal("100");
    private static final BigDecimal SOLDE_SIMULE = new BigDecimal("1000");

    @AggregateIdentifier
    private String id;
    private EtatVirement etat;

    protected VirementAggregate() {
    }

    @CommandHandler
    public VirementAggregate(CreerVirementCommand commande) {
        if (!StringUtils.hasText(commande.beneficiaireId()) || !StringUtils.hasText(commande.ribCompteDebite())
                || !StringUtils.hasText(commande.description()) || commande.date() == null || commande.type() == null) {
            throw refuser("Le bénéficiaire, le RIB débité, la description, la date et le type sont obligatoires.", false);
        }
        if (commande.montant() == null || commande.montant().compareTo(SEUIL_MONTANT) <= 0) {
            throw refuser("Le montant doit être strictement supérieur à 100 DH.", false);
        }
        if (!soldeSuffisant(commande.montant())) {
            throw refuser("Le solde du compte source est insuffisant.", false);
        }

        AggregateLifecycle.apply(new VirementCreeEvent(commande.id(), commande.beneficiaireId(),
                commande.ribCompteDebite(), commande.montant(), commande.description(), commande.date(),
                commande.type(), EtatVirement.PENDING));
    }

    @CommandHandler
    public void changerEtat(ChangerEtatVirementCommand commande) {
        if (commande.etat() == null) {
            throw refuser("Le nouvel état du virement est obligatoire.", false);
        }
        if (etat != EtatVirement.PENDING || commande.etat() == EtatVirement.PENDING) {
            throw refuser("Transition interdite de " + etat + " vers " + commande.etat() + ".", true);
        }

        AggregateLifecycle.apply(new EtatVirementChangeEvent(id, commande.etat()));
    }

    @EventSourcingHandler
    public void on(VirementCreeEvent evenement) {
        id = evenement.id();
        etat = evenement.etat();
    }

    @EventSourcingHandler
    public void on(EtatVirementChangeEvent evenement) {
        etat = evenement.etat();
    }

    // Simule le service du compte source avec le même solde pour chaque RIB.
    private boolean soldeSuffisant(BigDecimal montant) {
        return SOLDE_SIMULE.compareTo(montant) >= 0;
    }

    private CommandExecutionException refuser(String message, boolean transitionInterdite) {
        return new CommandExecutionException(message, null, new RejetVirement(message, transitionInterdite));
    }
}
