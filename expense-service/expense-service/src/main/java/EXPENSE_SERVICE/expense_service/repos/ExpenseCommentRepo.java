package EXPENSE_SERVICE.expense_service.repos;

import EXPENSE_SERVICE.expense_service.entities.ExpenseComment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ExpenseCommentRepo extends JpaRepository<ExpenseComment,Long> {

    Page<ExpenseComment> findByExpenseIdOrderByCreatedAtAsc(Long expenseId, Pageable pageable);
    Optional<ExpenseComment> findByIdAndExpenseId(Long id, Long expenseId);

}
