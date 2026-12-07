package net.ayoub.beneficiaireservice.commande.controllers;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import net.ayoub.beneficiaireservice.commande.commandes.CreerBeneficiaireCommand;
import net.ayoub.beneficiaireservice.dto.CreerBeneficiaireRequest;
import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventhandling.DomainEventMessage;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/beneficiaires")
public class BeneficiaireCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public BeneficiaireCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping("/add")
    @ApiResponse(responseCode = "201", description = "Bénéficiaire créé", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Données du bénéficiaire invalides")
    public CompletableFuture<ResponseEntity<Map<String, String>>> creer(@RequestBody CreerBeneficiaireRequest demande) {
        String id = UUID.randomUUID().toString();
        return commandGateway.send(new CreerBeneficiaireCommand(
                        id, demande.nom(), demande.prenom(), demande.rib(), demande.type()))
                .thenApply(resultat -> ResponseEntity.created(URI.create("/query/beneficiaires/" + id))
                        .body(Map.of("id", id)));
    }

    @GetMapping("/events/{id}")
    public List<?> listerEvenements(@PathVariable String id) {
        try (var evenements = eventStore.readEvents(id).asStream()) {
            return evenements.map(DomainEventMessage::getPayload).toList();
        }
    }

    @ExceptionHandler(CommandExecutionException.class)
    public ResponseEntity<Map<String, String>> traiterErreurMetier(CommandExecutionException exception) {
        if (exception.getDetails().orElse(null) instanceof String message) {
            return ResponseEntity.badRequest().body(Map.of("erreur", message));
        }
        throw exception;
    }
}
