package com.splitwise.balance_service.clients;

import com.splitwise.balance_service.dtos.ValidateGroupRequest;
import com.splitwise.balance_service.dtos.ValidateGroupResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "GROUP-SERVICE")
public interface GroupServiceClient {

    @PostMapping("/groups/internal/{groupId}/members/validate")
    ValidateGroupResponse validateMembers(
            @PathVariable("groupId") Long groupId,
            @RequestBody ValidateGroupRequest request
    );
}
