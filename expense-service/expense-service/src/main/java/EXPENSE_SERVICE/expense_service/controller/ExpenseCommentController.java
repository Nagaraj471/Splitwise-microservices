package EXPENSE_SERVICE.expense_service.controller;

import EXPENSE_SERVICE.expense_service.dtos.ExpenseCommentRequest;
import EXPENSE_SERVICE.expense_service.dtos.ExpenseCommentResponse;
import EXPENSE_SERVICE.expense_service.services.ExpenseCommentService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/comments")
@AllArgsConstructor
public class ExpenseCommentController {
    private final ExpenseCommentService expenseCommentService;


    @PostMapping("/add/expense/{expenseId}")
    public ResponseEntity<ExpenseCommentResponse> addComment(@PathVariable Long expenseId,
                                                             @RequestHeader("X-User-Id") Long userId,
                                                             @RequestBody ExpenseCommentRequest request){
        return expenseCommentService.addComment(expenseId,userId,request);
    }


    @GetMapping("/expense/{expenseId}")
    public ResponseEntity<Page<ExpenseCommentResponse>> getAllComments(
            @PathVariable Long expenseId, Pageable pageable){
        return ResponseEntity.ok(expenseCommentService.getAllComments(expenseId,pageable));
    }

    @DeleteMapping("/{commentId}/expense/{expenseId}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable Long commentId,
            @PathVariable Long expenseId,
            @RequestHeader("X-User-Id") Long userId) {

        expenseCommentService.deleteComment(
                commentId, expenseId, userId
        );

        return ResponseEntity.noContent().build();
    }
}
