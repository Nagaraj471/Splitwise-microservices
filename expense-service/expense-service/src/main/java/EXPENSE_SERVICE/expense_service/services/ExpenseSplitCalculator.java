package EXPENSE_SERVICE.expense_service.services;

import EXPENSE_SERVICE.expense_service.enums.SplitType;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ExpenseSplitCalculator {

    public List<Long> calculate(
            Long totalAmount,
            int participantCount,
            SplitType splitType,
            List<Long> splitValues
    ) {

        if (totalAmount == null || totalAmount <= 0) {
            throw new IllegalArgumentException("Total amount must be greater than zero");
        }

        if (participantCount <= 0) {
            throw new IllegalArgumentException("Participants cannot be empty");
        }

        if (splitType == null) {
            splitType = SplitType.EQUAL;
        }

        return switch (splitType) {
            case EQUAL -> calculateEqual(totalAmount, participantCount);
            case EXACT -> calculateExact(totalAmount, participantCount, splitValues);
            case PERCENTAGE -> calculatePercentage(totalAmount, participantCount, splitValues);
        };
    }

    private List<Long> calculateEqual(Long totalAmount, int participantCount) {

        long baseShare = totalAmount / participantCount;
        long remainder = totalAmount % participantCount;

        List<Long> shares = new ArrayList<>();

        for (int i = 0; i < participantCount; i++) {
            shares.add(baseShare + (i < remainder ? 1 : 0));
        }

        return shares;
    }

    private List<Long> calculateExact(
            Long totalAmount,
            int participantCount,
            List<Long> splitValues
    ) {

        validateSplitValues(participantCount, splitValues);

        if (splitValues.stream().anyMatch(value -> value < 0)) {
            throw new IllegalArgumentException("Split values cannot be negative");
        }

        long sum = splitValues.stream().mapToLong(Long::longValue).sum();

        if (sum != totalAmount) {
            throw new IllegalArgumentException("Exact split values must equal total amount");
        }

        return new ArrayList<>(splitValues);
    }

    private List<Long> calculatePercentage(
            Long totalAmount,
            int participantCount,
            List<Long> splitValues
    ) {

        validateSplitValues(participantCount, splitValues);

        if (splitValues.stream().anyMatch(value -> value < 0)) {
            throw new IllegalArgumentException("Percentages cannot be negative");
        }

        long percentageSum = splitValues.stream().mapToLong(Long::longValue).sum();

        if (percentageSum != 100) {
            throw new IllegalArgumentException("Percentages must add up to 100");
        }

        List<Long> shares = new ArrayList<>();
        long allocated = 0;

        for (int i = 0; i < participantCount; i++) {
            long share;

            if (i == participantCount - 1) {
                share = totalAmount - allocated;
            } else {
                share = totalAmount * splitValues.get(i) / 100;
            }

            shares.add(share);
            allocated += share;
        }

        return shares;
    }

    private void validateSplitValues(int participantCount, List<Long> splitValues) {

        if (splitValues == null || splitValues.size() != participantCount) {
            throw new IllegalArgumentException(
                    "Split values count must match participant count"
            );
        }
    }
}