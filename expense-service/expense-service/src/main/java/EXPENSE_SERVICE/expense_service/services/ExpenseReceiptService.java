package EXPENSE_SERVICE.expense_service.services;

import EXPENSE_SERVICE.expense_service.clients.GroupServiceClient;
import EXPENSE_SERVICE.expense_service.dtos.ExpenseReceiptResponse;
import EXPENSE_SERVICE.expense_service.dtos.ValidateGroupRequest;
import EXPENSE_SERVICE.expense_service.dtos.ValidateGroupResponse;
import EXPENSE_SERVICE.expense_service.entities.Expense;
import EXPENSE_SERVICE.expense_service.entities.ExpenseReceipt;
import EXPENSE_SERVICE.expense_service.exceptions.AccessDeniedException;
import EXPENSE_SERVICE.expense_service.exceptions.ResourceNotFoundException;
import EXPENSE_SERVICE.expense_service.repos.ExpenseReceiptRepo;
import EXPENSE_SERVICE.expense_service.repos.ExpenseRepo;
import lombok.AllArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
@AllArgsConstructor
public class ExpenseReceiptService {
    private final ExpenseReceiptRepo expenseReceiptRepo;
    private final ReceiptStorageService receiptStorageService;
    private final ExpenseRepo expenseRepo;
    private final GroupServiceClient groupServiceClient;
    public ExpenseReceiptResponse uploadReceipt(
            Long expenseId,
            Long userId,
            MultipartFile file
    ) throws IOException {
        Expense expense=expenseRepo.findById(expenseId)
                .orElseThrow(()->new ResourceNotFoundException("Resource not found"));
        ValidateGroupResponse response=groupServiceClient.validateMembers(expense.getGroupId(),new
                ValidateGroupRequest(List.of(userId)));
        if (!response.validUserIds().contains(userId)){
            throw new AccessDeniedException("user is not the member of this group");
        }
        String path= receiptStorageService.storeFile(file);
        ExpenseReceipt expenseReceipt=new ExpenseReceipt();
        expenseReceipt.setExpenseId(expenseId);
        expenseReceipt.setContentType(file.getContentType());
        expenseReceipt.setFileName(file.getOriginalFilename());
        expenseReceipt.setFilePath(path);
        expenseReceipt.setUploadedBy(userId);
        ExpenseReceipt savedReceipt;
        try {
            savedReceipt = expenseReceiptRepo.save(expenseReceipt);
        } catch (RuntimeException exception) {

            try {
                receiptStorageService.deleteFile(path);
            } catch (IOException cleanupException) {
                exception.addSuppressed(cleanupException);
            }

            throw exception;
        }
        return new ExpenseReceiptResponse(
                savedReceipt.getId(),
                savedReceipt.getExpenseId(),
                savedReceipt.getUploadedBy(),
                savedReceipt.getFileName(),
                savedReceipt.getContentType(),
                savedReceipt.getUploadedAt()
        );
    }
    public ResponseEntity<Resource> downloadReceipt(
            Long expenseId,
            Long receiptId,
            Long userId
    ) throws IOException {
        Expense expense=expenseRepo.findById(expenseId)
                .orElseThrow(()->new ResourceNotFoundException("Expense is not present"));
        ExpenseReceipt expenseReceipt=expenseReceiptRepo.findByIdAndExpenseId(receiptId,expenseId)
                .orElseThrow(()->new ResourceNotFoundException("Receipt not found"));
        ValidateGroupResponse response=groupServiceClient.validateMembers(expense.getGroupId(),
                new ValidateGroupRequest(List.of(userId)));
        if (!response.validUserIds().contains(userId)){
            throw new AccessDeniedException("user is not member of the group");
        }
        Resource resource= receiptStorageService.loadFile(expenseReceipt.getFilePath());
        ContentDisposition disposition=ContentDisposition.attachment()
                .filename(expenseReceipt.getFileName(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(expenseReceipt.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(resource);
    }

    public void deleteReceipt(Long expenseId, Long receiptId, Long userId) throws IOException {
        Expense expense=expenseRepo.findById(expenseId)
                .orElseThrow(()->new ResourceNotFoundException("Expense not found"));
        ExpenseReceipt expenseReceipt=expenseReceiptRepo.findByIdAndExpenseId(receiptId,expenseId)
                .orElseThrow(()->new ResourceNotFoundException("expense receipt not found"));
        ValidateGroupResponse response=groupServiceClient.validateMembers(expense.getGroupId(),
                new ValidateGroupRequest(List.of(userId)));
        if (!response.validUserIds().contains(userId)){
            throw new AccessDeniedException("user is not member of the group");
        }
        if (!expenseReceipt.getUploadedBy().equals(userId)){
            throw new AccessDeniedException("the user is not the owner of the file");
        }
        receiptStorageService.deleteFile(expenseReceipt.getFilePath());
        expenseReceiptRepo.delete(expenseReceipt);

    }
}

