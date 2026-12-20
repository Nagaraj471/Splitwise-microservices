package EXPENSE_SERVICE.expense_service.repos;

import EXPENSE_SERVICE.expense_service.entities.ExpenseActivity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ExpenseActivityRepo extends JpaRepository<ExpenseActivity,Long> {

    Page<ExpenseActivity> findByExpenseIdOrderByCreatedAtAsc(Long expenseId, Pageable pageable);
}
