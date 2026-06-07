package pt.ipcb.ad.payment_service.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pt.ipcb.ad.payment_service.models.Transaction;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    // Ver histórico de um utilizador (seja como pagador ou recebedor)
    List<Transaction> findByPayerId(Long payerId);
    List<Transaction> findByPayeeId(Long payeeId);
}