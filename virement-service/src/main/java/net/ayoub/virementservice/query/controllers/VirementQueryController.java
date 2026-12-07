package net.ayoub.virementservice.query.controllers;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import net.ayoub.virementservice.query.entities.Virement;
import net.ayoub.virementservice.query.queries.ListerVirementsQuery;
import net.ayoub.virementservice.query.queries.TrouverVirementQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/query/virements")
public class VirementQueryController {

    private final QueryGateway queryGateway;

    public VirementQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/all")
    public CompletableFuture<Virement[]> lister() {
        return queryGateway.query(new ListerVirementsQuery(), ResponseTypes.instanceOf(Virement[].class));
    }

    @GetMapping("/{id}")
    @ApiResponse(responseCode = "200", description = "Virement trouvé", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "404", description = "Virement introuvable")
    public CompletableFuture<ResponseEntity<Virement>> trouver(@PathVariable String id) {
        return queryGateway.query(new TrouverVirementQuery(id), ResponseTypes.optionalInstanceOf(Virement.class))
                .thenApply(ResponseEntity::of);
    }
}
