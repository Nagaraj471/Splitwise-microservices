package EXPENSE_SERVICE.expense_service.services;

import EXPENSE_SERVICE.expense_service.clients.GroupServiceClient;
import EXPENSE_SERVICE.expense_service.dtos.ExpenseCommentRequest;
import EXPENSE_SERVICE.expense_service.dtos.ExpenseCommentResponse;
import EXPENSE_SERVICE.expense_service.dtos.ValidateGroupRequest;
import EXPENSE_SERVICE.expense_service.dtos.ValidateGroupResponse;
import EXPENSE_SERVICE.expense_service.entities.Expense;
import EXPENSE_SERVICE.expense_service.entities.ExpenseComment;
import EXPENSE_SERVICE.expense_service.exceptions.AccessDeniedException;
import EXPENSE_SERVICE.expense_service.exceptions.ResourceNotFoundException;
import EXPENSE_SERVICE.expense_service.repos.ExpenseCommentRepo;
import EXPENSE_SERVICE.expense_service.repos.ExpenseRepo;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
public class ExpenseCommentService {
    private final ExpenseCommentRepo expenseCommentRepo;
    private final ExpenseRepo expenseRepo;
    private final GroupServiceClient groupServiceClient;
    public ResponseEntity<ExpenseCommentResponse> addComment(Long expenseId,
                                                             Long userId,
                                                             ExpenseCommentRequest request){
        Expense expense=expenseRepo.findById(expenseId).
                orElseThrow(()-> new ResourceNotFoundException("Expense is not found"));
        ValidateGroupResponse response=
                groupServiceClient.validateMembers(expense.getGroupId(),new ValidateGroupRequest(List.of(userId)));

        if(response==null || response.validUserIds()==null || !response.validUserIds().contains(userId)){
            throw new AccessDeniedException("user is not a member of this group");
        }
                ExpenseComment comment=new ExpenseComment();
        comment.setMessage(request.message());
        comment.setExpenseId(expenseId);
        comment.setUserId(userId);
        comment.setCreatedAt(LocalDateTime.now());
        expenseCommentRepo.save(comment);
        ExpenseCommentResponse expenseCommentResponse=new ExpenseCommentResponse(comment.getId(),
                        comment.getExpenseId(),
                        comment.getUserId(),
                comment.getMessage(),
                comment.getCreatedAt());
        return ResponseEntity.ok(expenseCommentResponse);
    }
    public void deleteComment(
            Long commentId,
            Long expenseId,
            Long userId) {

        ExpenseComment comment = expenseCommentRepo
                .findByIdAndExpenseId(commentId, expenseId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Comment not found"));

        if (!comment.getUserId().equals(userId)) {
            throw new AccessDeniedException(
                    "You can only delete your own comments");
        }

        expenseCommentRepo.delete(comment);
    }

    public Page<ExpenseCommentResponse> getAllComments(Long expenseId, Pageable pageable){
        Page<ExpenseComment> comments=expenseCommentRepo.findByExpenseIdOrderByCreatedAtAsc(expenseId,pageable);
        return comments.map(
                comment->
                        new ExpenseCommentResponse(
                                comment.getId(),
                                comment.getExpenseId(),
                                comment.getUserId(),
                                comment.getMessage(),
                                comment.getCreatedAt()
                        )
        );


    }
}
