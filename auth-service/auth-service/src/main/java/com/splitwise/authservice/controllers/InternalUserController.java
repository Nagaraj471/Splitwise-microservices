package com.splitwise.authservice.controllers;

import com.splitwise.authservice.dtos.UserEmailResponse;
import com.splitwise.authservice.services.InternalUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/users")
public class InternalUserController {

    private final InternalUserService internalUserService;

    @GetMapping("/{userId}/email")
    public ResponseEntity<UserEmailResponse> getUserEmail(
            @PathVariable Long userId
    ) {
        return ResponseEntity.ok(
                internalUserService.getUserMail(userId)
        );
    }
}