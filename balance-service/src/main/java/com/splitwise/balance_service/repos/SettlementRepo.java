package com.splitwise.balance_service.repos;

import com.splitwise.balance_service.dtos.SettlementResponse;
import com.splitwise.balance_service.entities.Settlement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SettlementRepo extends JpaRepository<Settlement,Long> {
        Optional<Settlement> findByIdAndGroupId(Long id,Long groupId);
        Page<Settlement> findByGroupIdOrderByCreatedAtDesc(Long groupId, Pageable pageable);
}
