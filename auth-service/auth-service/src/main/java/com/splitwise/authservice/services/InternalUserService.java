package com.splitwise.authservice.services;

import com.splitwise.authservice.dtos.UserEmailResponse;
import com.splitwise.authservice.entity.AuthUser;
import com.splitwise.authservice.repositories.AuthUserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class InternalUserService {
    private final AuthUserRepo authUserRepo;

    public UserEmailResponse getUserMail(Long userId) {
        AuthUser authUser = authUserRepo.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User Not found"
                ));
        if (!authUser.isEnabled()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User not found"
            );
        }
        return new UserEmailResponse(authUser.getEmail());
    }
}
