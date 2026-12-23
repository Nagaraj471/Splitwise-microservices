package EXPENSE_SERVICE.expense_service.repos;

import EXPENSE_SERVICE.expense_service.entities.OutboxEvent;
import EXPENSE_SERVICE.expense_service.enums.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OutBoxEventRepo extends JpaRepository<OutboxEvent,Long> {

    Page<OutboxEvent> findByStatus(Status status, Pageable pageable);
}
