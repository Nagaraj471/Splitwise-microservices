package com.splitwise.balance_service.repos;

import com.splitwise.balance_service.entities.Settlement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SettlementRepo extends JpaRepository<Settlement,Long> {
        Optional<Settlement> findByIdAndGroupId(Long id,Long groupId);

}
