package com.example.library;

import java.util.List;

public record PageResult<T>(List<T> items, int page, int totalPages) {
}
