package net.ayoub.virementservice.query.handlers;

import net.ayoub.virementservice.query.entities.Virement;
import net.ayoub.virementservice.query.queries.ListerVirementsQuery;
import net.ayoub.virementservice.query.queries.TrouverVirementQuery;
import net.ayoub.virementservice.query.repository.VirementRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class VirementQueryHandler {

    private final VirementRepository repository;

    public VirementQueryHandler(VirementRepository repository) {
        this.repository = repository;
    }

    @QueryHandler
    public Virement[] handle(ListerVirementsQuery requete) {
        return repository.findAll().toArray(Virement[]::new);
    }

    @QueryHandler
    public Optional<Virement> handle(TrouverVirementQuery requete) {
        return repository.findById(requete.id());
    }
}
