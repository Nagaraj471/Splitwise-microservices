package EXPENSE_SERVICE.expense_service.dtos;

import java.time.LocalDateTime;

public record ExpenseReceiptResponse(
        Long id,
        Long expenseId,
        Long uploadedBy,
        String fileName,
        String contentType,
        LocalDateTime uploadedAt

) {
}
