package ma.bank.transfer.query.repository;

import ma.bank.transfer.query.model.TransferProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface TransferRepository extends JpaRepository<TransferProjection, UUID> { }
