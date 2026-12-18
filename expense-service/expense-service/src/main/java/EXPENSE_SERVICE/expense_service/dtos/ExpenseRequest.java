package EXPENSE_SERVICE.expense_service.dtos;

import EXPENSE_SERVICE.expense_service.enums.SplitType;

import java.util.List;

public record ExpenseRequest(
        Long groupId,
        String description,
        Long totalAmount,
        List<Long> participants,
        SplitType splitType,
        List<Long> splitValues
) {
}
