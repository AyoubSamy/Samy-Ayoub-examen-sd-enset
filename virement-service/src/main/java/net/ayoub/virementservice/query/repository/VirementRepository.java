package net.ayoub.virementservice.query.repository;

import net.ayoub.virementservice.query.entities.Virement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VirementRepository extends JpaRepository<Virement, String> {
}
