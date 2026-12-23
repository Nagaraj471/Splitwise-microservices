
package EXPENSE_SERVICE.expense_service.services;

import EXPENSE_SERVICE.expense_service.clients.GroupServiceClient;
import EXPENSE_SERVICE.expense_service.dtos.*;
import EXPENSE_SERVICE.expense_service.entities.Expense;
import EXPENSE_SERVICE.expense_service.entities.ExpenseActivity;
import EXPENSE_SERVICE.expense_service.entities.ExpenseSplit;
import EXPENSE_SERVICE.expense_service.entities.OutboxEvent;
import EXPENSE_SERVICE.expense_service.enums.ExpenseActivityAction;
import EXPENSE_SERVICE.expense_service.enums.Status;
import EXPENSE_SERVICE.expense_service.events.ExpenseEventProducer;
import EXPENSE_SERVICE.expense_service.exceptions.AccessDeniedException;
import EXPENSE_SERVICE.expense_service.exceptions.InvalidParticipantCountException;
import EXPENSE_SERVICE.expense_service.exceptions.MemberNotFoundException;
import EXPENSE_SERVICE.expense_service.exceptions.ResourceNotFoundException;
import EXPENSE_SERVICE.expense_service.repos.ExpenseActivityRepo;
import EXPENSE_SERVICE.expense_service.repos.ExpenseRepo;
import EXPENSE_SERVICE.expense_service.repos.OutBoxEventRepo;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Service
@AllArgsConstructor
public class ExpenseService {

    private final ObjectMapper objectMapper;
    private final GroupServiceClient groupServiceClient;
    private final ExpenseSplitCalculator expenseSplitCalculator;
    private final ExpenseRepo expenseRepo;
    private final ExpenseActivityRepo expenseActivityRepo;
    private final ExpenseEventProducer expenseEventProducer;
    private final OutBoxEventRepo outBoxEventRepo;
    public ValidateGroupResponse validate(Long groupId, List<Long> participants) {

        if (participants.size() != participants.stream().distinct().count()) {
            throw new IllegalArgumentException("Duplicate members are not allowed");
        }

        ValidateGroupResponse response = groupServiceClient.validateMembers(
                groupId,
                new ValidateGroupRequest(participants)
        );

        if (!response.validUserIds().containsAll(participants)) {
            throw new IllegalArgumentException("Invalid group participants");
        }

        return response;
    }

    @Transactional
    public ExpenseResponse updateExpense(
            Long expenseId,
            Long requesterId,
            ExpenseRequest expenseRequest
    ) {

        Expense expense = expenseRepo.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("The expense is not found"));

        if (!requesterId.equals(expense.getPaidBy())) {
            throw new AccessDeniedException(
                    "This member is not allowed to update the expense"
            );
        }

        List<Long> participants = expenseRequest.participants();

        if (participants == null || participants.isEmpty()) {
            throw new InvalidParticipantCountException("Participants cannot be empty");
        }

        if (participants.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Participant IDs cannot be null");
        }

        if (new HashSet<>(participants).size() != participants.size()) {
            throw new IllegalArgumentException("Duplicate participants are not allowed");
        }

        if (!participants.contains(requesterId)) {
            throw new InvalidParticipantCountException(
                    "Payer must be included in participants"
            );
        }

        ValidateGroupResponse validIds = groupServiceClient.validateMembers(
                expense.getGroupId(),
                new ValidateGroupRequest(participants)
        );

        if (validIds == null || validIds.validUserIds() == null
                || !new HashSet<>(validIds.validUserIds()).containsAll(participants)) {

            throw new MemberNotFoundException(
                    "One or more participants are not valid group members"
            );
        }

        // Calculate shares using the requested split type
        List<Long> shares = expenseSplitCalculator.calculate(
                expenseRequest.totalAmount(),
                participants.size(),
                expenseRequest.splitType(),
                expenseRequest.splitValues()
        );

        expense.setDescription(expenseRequest.description());
        expense.setTotalAmount(
                BigDecimal.valueOf(expenseRequest.totalAmount())
        );

        expense.getExpenseSplitList().clear();

        for (int i = 0; i < participants.size(); i++) {

            ExpenseSplit split = new ExpenseSplit();

            split.setUserId(participants.get(i));
            split.setShareAmount(BigDecimal.valueOf(shares.get(i)));
            split.setExpense(expense);

            expense.getExpenseSplitList().add(split);
        }

        Expense updatedExpense = expenseRepo.save(expense);
        ExpenseActivity expenseActivity=new ExpenseActivity();
        expenseActivity.setExpenseId(updatedExpense.getId());
        expenseActivity.setUserId(requesterId);
        expenseActivity.setDetails("Expense is updated ");
        expenseActivity.setExpenseActivityAction(ExpenseActivityAction.UPDATED);
        expenseActivityRepo.save(expenseActivity);
        List<ExpenseSplitResponse> splitResponses =
                updatedExpense.getExpenseSplitList()
                        .stream()
                        .map(split -> new ExpenseSplitResponse(
                                split.getId(),
                                split.getUserId(),
                                split.getShareAmount()
                        ))
                        .toList();

        return new ExpenseResponse(
                updatedExpense.getId(),
                updatedExpense.getGroupId(),
                updatedExpense.getDescription(),
                updatedExpense.getTotalAmount(),
                updatedExpense.getPaidBy(),
                updatedExpense.getCreatedAt(),
                splitResponses
        );
    }

    public List<ExpenseResponse> getExpenseByGroupId(Long groupId) {

        List<Expense> expenses = expenseRepo.findByGroupId(groupId);

        return expenses.stream()
                .map(expense -> {

                    List<ExpenseSplitResponse> splitResponses =
                            expense.getExpenseSplitList()
                                    .stream()
                                    .map(split -> new ExpenseSplitResponse(
                                            split.getId(),
                                            split.getUserId(),
                                            split.getShareAmount()
                                    ))
                                    .toList();

                    return new ExpenseResponse(
                            expense.getId(),
                            expense.getGroupId(),
                            expense.getDescription(),
                            expense.getTotalAmount(),
                            expense.getPaidBy(),
                            expense.getCreatedAt(),
                            splitResponses
                    );
                })
                .toList();
    }

    public ExpenseResponse getExpenseById(Long expenseId) {

        Expense expense = expenseRepo.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Resource Not Found Exception"
                ));

        List<ExpenseSplitResponse> splitResponses =
                expense.getExpenseSplitList()
                        .stream()
                        .map(split -> new ExpenseSplitResponse(
                                split.getId(),
                                split.getUserId(),
                                split.getShareAmount()
                        ))
                        .toList();

        return new ExpenseResponse(
                expense.getId(),
                expense.getGroupId(),
                expense.getDescription(),
                expense.getTotalAmount(),
                expense.getPaidBy(),
                expense.getCreatedAt(),
                splitResponses
        );
    }

    @Transactional
    public void delExpense(Long requesterId, Long expenseId) {

        Expense expense = expenseRepo.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense Not Found"));

        if (!requesterId.equals(expense.getPaidBy())) {
            throw new AccessDeniedException(
                    "You are not allowed to delete this expense"
            );
        }
        ExpenseActivity expenseActivity=new ExpenseActivity();
        expenseActivity.setExpenseId(expense.getId());
        expenseActivity.setUserId(requesterId);
        expenseActivity.setDetails("Expense is deleted ");
        expenseActivity.setExpenseActivityAction(ExpenseActivityAction.DELETED);
        expenseActivityRepo.save(expenseActivity);
        expenseRepo.delete(expense);
    }

    @Transactional
    public ExpenseResponse createExpense(Long paidBy, @Valid ExpenseRequest request) {

        List<Long> participants = request.participants();

        if (participants == null || participants.isEmpty()) {
            throw new IllegalArgumentException("At least one participant is required");
        }

        if (participants.contains(null)) {
            throw new IllegalArgumentException("Participants cannot be null");
        }

        Set<Long> uniqueParticipants = new HashSet<>(participants);

        if (uniqueParticipants.size() != participants.size()) {
            throw new IllegalArgumentException("Duplicate participants are not allowed");
        }

        if (paidBy == null) {
            throw new IllegalArgumentException("Payer ID cannot be null");
        }

        Set<Long> membersToValidate = new HashSet<>(participants);
        membersToValidate.add(paidBy);

        ValidateGroupResponse response = groupServiceClient.validateMembers(
                request.groupId(),
                new ValidateGroupRequest(new ArrayList<>(membersToValidate))
        );

        if (response == null || response.validUserIds() == null
                || !response.validUserIds().containsAll(membersToValidate)) {

            throw new MemberNotFoundException(
                    "Payer or participants are not valid group members"
            );
        }

        // Calculate shares using the requested split type
        List<Long> shares = expenseSplitCalculator.calculate(
                request.totalAmount(),
                participants.size(),
                request.splitType(),
                request.splitValues()
        );

        Expense expense = new Expense();

        expense.setGroupId(request.groupId());
        expense.setTotalAmount(BigDecimal.valueOf(request.totalAmount()));
        expense.setDescription(request.description());
        expense.setPaidBy(paidBy);

        for (int i = 0; i < participants.size(); i++) {

            ExpenseSplit expenseSplit = new ExpenseSplit();

            expenseSplit.setUserId(participants.get(i));
            expenseSplit.setShareAmount(BigDecimal.valueOf(shares.get(i)));
            expenseSplit.setExpense(expense);

            expense.getExpenseSplitList().add(expenseSplit);
        }

        Expense savedExpense = expenseRepo.save(expense);
        ExpenseActivity expenseActivity=new ExpenseActivity();
        expenseActivity.setExpenseId(savedExpense.getId());
        expenseActivity.setUserId(paidBy);
        expenseActivity.setDetails("Expense is created ");
        expenseActivity.setExpenseActivityAction(ExpenseActivityAction.CREATED);
        expenseActivityRepo.save(expenseActivity);
        List<ExpenseSplitResponse> splitResponses =
                savedExpense.getExpenseSplitList()
                        .stream()
                        .map(expenseSplit -> new ExpenseSplitResponse(
                                expenseSplit.getId(),
                                expenseSplit.getUserId(),
                                expenseSplit.getShareAmount()
                        ))
                        .toList();
        UUID eventId = UUID.randomUUID();

        ExpenseCreatedEvent expenseCreatedEvent=new ExpenseCreatedEvent(
        eventId,
          savedExpense.getId(),
                savedExpense.getGroupId(),
                paidBy,
                savedExpense.getTotalAmount().longValue(),
                Instant.now(),
               savedExpense.getExpenseSplitList()
                       .stream()
                       .map(ExpenseSplit::getUserId)
                       .toList()
        );
        try{
            String payload=objectMapper.writeValueAsString(expenseCreatedEvent);
            OutboxEvent outboxEvent = new OutboxEvent();
            outboxEvent.setEventId(eventId);
            outboxEvent.setAggregateType("EXPENSE");
            outboxEvent.setAggregateId(savedExpense.getId());
            outboxEvent.setEventType("EXPENSE_CREATED");
            outboxEvent.setPayload(payload);
            outboxEvent.setStatus(Status.PENDING);

            outBoxEventRepo.save(outboxEvent);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize expense event", e);
        }
        return new ExpenseResponse(
                savedExpense.getId(),
                savedExpense.getGroupId(),
                savedExpense.getDescription(),
                savedExpense.getTotalAmount(),
                savedExpense.getPaidBy(),
                savedExpense.getCreatedAt(),
                splitResponses
        );
    }
}
