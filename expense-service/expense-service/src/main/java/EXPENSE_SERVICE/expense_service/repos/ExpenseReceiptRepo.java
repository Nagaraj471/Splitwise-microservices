package EXPENSE_SERVICE.expense_service.repos;

import EXPENSE_SERVICE.expense_service.entities.ExpenseReceipt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExpenseReceiptRepo extends JpaRepository<ExpenseReceipt, Long> {

    List<ExpenseReceipt> findByExpenseIdOrderByUploadedAtDesc(Long expenseId);

    Optional<ExpenseReceipt> findByIdAndExpenseId(Long id, Long expenseId);
}