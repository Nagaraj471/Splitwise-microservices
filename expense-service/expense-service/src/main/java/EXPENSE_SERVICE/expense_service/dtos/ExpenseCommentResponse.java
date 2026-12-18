package EXPENSE_SERVICE.expense_service.dtos;

import java.time.LocalDateTime;

public record ExpenseCommentResponse(
        Long id,
        Long expenseId,
        Long userId,
        String message,
        LocalDateTime createdAt
) {
}
