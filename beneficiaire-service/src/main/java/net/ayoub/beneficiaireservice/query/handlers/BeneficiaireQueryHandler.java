package net.ayoub.beneficiaireservice.query.handlers;

import net.ayoub.beneficiaireservice.query.entities.Beneficiaire;
import net.ayoub.beneficiaireservice.query.queries.ListerBeneficiairesQuery;
import net.ayoub.beneficiaireservice.query.queries.TrouverBeneficiaireQuery;
import net.ayoub.beneficiaireservice.query.repository.BeneficiaireRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class BeneficiaireQueryHandler {

    private final BeneficiaireRepository repository;

    public BeneficiaireQueryHandler(BeneficiaireRepository repository) {
        this.repository = repository;
    }

    @QueryHandler
    public Beneficiaire[] handle(ListerBeneficiairesQuery requete) {
        return repository.findAll().toArray(Beneficiaire[]::new);
    }

    @QueryHandler
    public Optional<Beneficiaire> handle(TrouverBeneficiaireQuery requete) {
        return repository.findById(requete.id());
    }
}
