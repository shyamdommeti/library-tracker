package com.example.library;

import jakarta.validation.constraints.*;

public record BorrowRequest(@NotNull Long memberId) {
}
