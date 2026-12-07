package net.ayoub.beneficiaireservice.query.controllers;

import net.ayoub.beneficiaireservice.query.entities.Beneficiaire;
import net.ayoub.beneficiaireservice.query.queries.ListerBeneficiairesQuery;
import net.ayoub.beneficiaireservice.query.queries.TrouverBeneficiaireQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/query/beneficiaires")
public class BeneficiaireQueryController {

    private final QueryGateway queryGateway;

    public BeneficiaireQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/all")
    public CompletableFuture<List<Beneficiaire>> lister() {
        return queryGateway.query(new ListerBeneficiairesQuery(), ResponseTypes.multipleInstancesOf(Beneficiaire.class));
    }

    @GetMapping("/{id}")
    public CompletableFuture<ResponseEntity<Beneficiaire>> trouver(@PathVariable String id) {
        return queryGateway.query(new TrouverBeneficiaireQuery(id), ResponseTypes.optionalInstanceOf(Beneficiaire.class))
                .thenApply(ResponseEntity::of);
    }
}
