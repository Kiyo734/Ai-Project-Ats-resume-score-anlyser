package com.analyzer.airesume.controller;

import com.analyzer.airesume.security.CurrentUser;
import com.analyzer.airesume.security.UserPrincipal;
import lombok.Builder;
import lombok.Data;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {

    @GetMapping("/me")
    public ResponseEntity<UserSummary> getCurrentUser(@CurrentUser UserPrincipal currentUser) {
        UserSummary userSummary = UserSummary.builder()
                .id(currentUser.getId())
                .email(currentUser.getEmail())
                .role(currentUser.getAuthorities().iterator().next().getAuthority())
                .build();
        return ResponseEntity.ok(userSummary);
    }

    @Data
    @Builder
    public static class UserSummary {
        private Long id;
        private String email;
        private String role;
    }
}
