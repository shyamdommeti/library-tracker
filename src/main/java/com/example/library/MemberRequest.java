package com.example.library;

import jakarta.validation.constraints.*;

public record MemberRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Email @Size(max = 255) String email) {
}
