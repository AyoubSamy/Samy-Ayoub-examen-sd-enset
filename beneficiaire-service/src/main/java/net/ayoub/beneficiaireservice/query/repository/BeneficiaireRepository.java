package net.ayoub.beneficiaireservice.query.repository;

import net.ayoub.beneficiaireservice.query.entities.Beneficiaire;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BeneficiaireRepository extends JpaRepository<Beneficiaire, String> {
}
