package EXPENSE_SERVICE.expense_service.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ExpenseCommentRequest(
        @NotBlank(message = "Message should not be blank")
        @Size(max=1000,message = "Comment cannot exceed 1000 characters")
        String message
) {
}
