package net.ayoub.virementservice.commande.controllers;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import net.ayoub.virementservice.commande.commandes.ChangerEtatVirementCommand;
import net.ayoub.virementservice.commande.commandes.CreerVirementCommand;
import net.ayoub.virementservice.commande.commandes.RejetVirement;
import net.ayoub.virementservice.commande.events.EtatVirementChangeEvent;
import net.ayoub.virementservice.commande.events.VirementCreeEvent;
import net.ayoub.virementservice.dto.ChangerEtatVirementRequest;
import net.ayoub.virementservice.dto.CreerVirementRequest;
import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/virements")
public class VirementCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public VirementCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping("/add")
    @ApiResponse(responseCode = "201", description = "Virement créé en PENDING", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Données invalides, montant insuffisant ou solde insuffisant")
    public CompletableFuture<ResponseEntity<Map<String, String>>> creer(@RequestBody CreerVirementRequest demande) {
        String id = UUID.randomUUID().toString();
        Instant date = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        return commandGateway.send(new CreerVirementCommand(id, demande.beneficiaireId(), demande.ribCompteDebite(),
                        demande.montant(), demande.description(), date, demande.type()))
                .thenApply(resultat -> ResponseEntity.created(URI.create("/query/virements/" + id))
                        .body(Map.of("id", id)));
    }

    @PatchMapping("/{id}/etat")
    @ApiResponse(responseCode = "204", description = "État modifié")
    @ApiResponse(responseCode = "400", description = "Nouvel état invalide")
    @ApiResponse(responseCode = "404", description = "Virement introuvable")
    @ApiResponse(responseCode = "409", description = "Transition interdite")
    public CompletableFuture<ResponseEntity<Void>> changerEtat(@PathVariable String id,
                                                               @RequestBody ChangerEtatVirementRequest demande) {
        try (var historique = eventStore.readEvents(id).asStream()) {
            if (historique.findFirst().filter(evenement -> evenement.getPayloadType() == VirementCreeEvent.class).isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Virement introuvable.");
            }
        }
        return commandGateway.send(new ChangerEtatVirementCommand(id, demande.etat()))
                .thenApply(resultat -> ResponseEntity.noContent().build());
    }

    @GetMapping("/events/{id}")
    public List<EvenementVirement> listerEvenements(@PathVariable String id) {
        try (var evenements = eventStore.readEvents(id).asStream()) {
            return evenements.filter(evenement -> evenement.getPayloadType() == VirementCreeEvent.class
                            || evenement.getPayloadType() == EtatVirementChangeEvent.class)
                    .map(evenement -> new EvenementVirement(
                            evenement.getPayloadType().getSimpleName(), evenement.getPayload()))
                    .toList();
        }
    }

    @ExceptionHandler(CommandExecutionException.class)
    public ResponseEntity<Map<String, String>> traiterCommandeRefusee(CommandExecutionException exception) {
        if (exception.getDetails().orElse(null) instanceof RejetVirement rejet) {
            HttpStatus statut = rejet.transitionInterdite() ? HttpStatus.CONFLICT : HttpStatus.BAD_REQUEST;
            return ResponseEntity.status(statut).body(Map.of("erreur", rejet.message()));
        }
        throw exception;
    }

    public record EvenementVirement(String type, Object donnees) {
    }
}
