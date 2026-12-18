package com.splitwise.balance_service.services;

import com.splitwise.balance_service.clients.GroupServiceClient;
import com.splitwise.balance_service.dtos.SettlementResponse;
import com.splitwise.balance_service.dtos.ValidateGroupRequest;
import com.splitwise.balance_service.dtos.ValidateGroupResponse;
import com.splitwise.balance_service.dtos.ValidateMemberResponse;
import com.splitwise.balance_service.entities.Settlement;
import com.splitwise.balance_service.enums.Status;
import com.splitwise.balance_service.exceptions.ResourceNotFoundException;
import com.splitwise.balance_service.repos.SettlementRepo;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@AllArgsConstructor
public class SettlementService {
    private final SettlementRepo settlementRepo;
    private final GroupServiceClient groupServiceClient;


    public Settlement createSettlement(
            Long groupId,
            Long fromUserId,
            Long toUserId,
            BigDecimal amount
    ){
        if (fromUserId.equals(toUserId)){
            throw new IllegalArgumentException("Payer And Receiver cannot be the same");
        }
        if (amount==null || amount.compareTo(BigDecimal.ZERO)<=0){
            throw new IllegalArgumentException("Settlement amount must be positive");
        }
        ValidateGroupRequest request=new ValidateGroupRequest(List.of(fromUserId,toUserId));
        ValidateGroupResponse response=groupServiceClient.validateMembers(groupId,request);
        Set<Long> validIds = new HashSet<>(response.validUserIds());

        if (!validIds.containsAll(List.of(fromUserId, toUserId))) {
            throw new IllegalArgumentException("Both users must belong to same group");
        }
       Settlement settlement=Settlement.create(
               groupId,
               fromUserId,
               toUserId,
               amount
       );
       return settlementRepo.save(settlement);
    }

    @Transactional
    public Settlement completeSettlement(
            Long settlementId,Long groupId,Long requesterId
    ){
        Settlement settlement=settlementRepo.findByIdAndGroupId(settlementId,groupId)
                .orElseThrow(()->new ResourceNotFoundException("Resource not found "));
        if (!requesterId.equals(settlement.getToUserId())){
            throw new IllegalArgumentException("requester is not to user id");
        }
        if (settlement.getStatus() != Status.PENDING){
            throw new IllegalStateException("Only pending settlements can be completed");
        }
        settlement.complete();
       return settlementRepo.save(settlement);

    }

    @Transactional
    public Settlement rejectSettlement(
            Long settlementId,Long groupId,Long requesterId
    ){
        Settlement settlement=settlementRepo.findByIdAndGroupId(settlementId,groupId)
                .orElseThrow(()->new ResourceNotFoundException("Resource not found "));
        if (!requesterId.equals(settlement.getToUserId())){
            throw new IllegalArgumentException("requester is not to user id");
        }
        if (settlement.getStatus() != Status.PENDING){
            throw new IllegalStateException("Only pending settlements can be rejected");
        }
        settlement.reject();
        return settlementRepo.save(settlement);

    }

    public Page<SettlementResponse> getSettlementHistory(Long groupId,
                                                         Pageable pageable) {



        Page<Settlement> settlements =
                settlementRepo.findByGroupIdOrderByCreatedAtDesc(groupId,pageable);



      return settlements.map(settlement -> new SettlementResponse(
              settlement.getId(),
              settlement.getGroupId(),
              settlement.getFromUserId(),
              settlement.getToUserId(),
              settlement.getAmount(),
              settlement.getStatus(),
              settlement.getCreatedAt(),
              settlement.getUpdatedAt()
      ));
    }
}
