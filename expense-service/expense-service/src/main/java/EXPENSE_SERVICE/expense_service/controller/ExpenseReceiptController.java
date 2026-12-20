package EXPENSE_SERVICE.expense_service.controller;

import EXPENSE_SERVICE.expense_service.dtos.ExpenseReceiptResponse;
import EXPENSE_SERVICE.expense_service.services.ExpenseReceiptService;
import lombok.AllArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/expenses")
@AllArgsConstructor
public class ExpenseReceiptController {
    private final ExpenseReceiptService expenseReceiptService;

    @PostMapping(
            value = "/{expenseId}/receipts",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ExpenseReceiptResponse uploadReceipt(
            @PathVariable Long expenseId,
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam("file") MultipartFile file
    ) throws IOException {
    return expenseReceiptService.uploadReceipt(expenseId,userId,file);
    }

    @GetMapping("/{expenseId}/receipts/{receiptId}")
    public ResponseEntity<Resource> downloadReceipt(
            @PathVariable Long expenseId,
            @PathVariable Long receiptId,
            @RequestHeader("X-User-Id") Long userId
    ) throws IOException {

        return expenseReceiptService.downloadReceipt(
                expenseId, receiptId, userId
        );
    }

    @DeleteMapping("/{expenseId}/receipts/{receiptId}")
    public ResponseEntity<Void> deleteReceipt(
            @PathVariable Long expenseId,
            @PathVariable Long receiptId,
            @RequestHeader("X-User-Id") Long userId
    ) throws IOException {

        expenseReceiptService.deleteReceipt(expenseId, receiptId, userId);

        return ResponseEntity.noContent().build();
    }
}
