package EXPENSE_SERVICE.expense_service.repos;

import EXPENSE_SERVICE.expense_service.dtos.ExpenseResponse;
import EXPENSE_SERVICE.expense_service.entities.Expense;
import EXPENSE_SERVICE.expense_service.entities.ExpenseSplit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpenseRepo extends JpaRepository<Expense,Long> {
    List<Expense> findByGroupId(Long groupId);

}
