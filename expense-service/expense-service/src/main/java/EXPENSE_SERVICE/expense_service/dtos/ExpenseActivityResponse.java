package EXPENSE_SERVICE.expense_service.dtos;

import EXPENSE_SERVICE.expense_service.enums.ExpenseActivityAction;

import java.time.LocalDateTime;

public record ExpenseActivityResponse(
        Long id,
        Long expenseId,
        Long userId,
        ExpenseActivityAction action,
        String details,
        LocalDateTime createdAt
) {
}
