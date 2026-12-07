package ma.bank.beneficiary.query.repository;

import ma.bank.beneficiary.query.model.BeneficiaryProjection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BeneficiaryRepository extends JpaRepository<BeneficiaryProjection, UUID> { }
