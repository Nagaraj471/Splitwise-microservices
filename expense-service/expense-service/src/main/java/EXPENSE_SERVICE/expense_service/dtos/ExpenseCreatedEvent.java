package EXPENSE_SERVICE.expense_service.dtos;

import java.time.Instant;
import java.util.UUID;

public record ExpenseCreatedEvent(
        UUID eventId,
        Long expenseId,
        Long groupId,
        Long payerId,
        Long totalAmount,
        Instant occurredAt
) {
}
