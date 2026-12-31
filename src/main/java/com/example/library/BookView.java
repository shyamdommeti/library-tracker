package com.example.library;

import java.time.LocalDate;

public record BookView(Long id, String title, String author, String isbn,
        String borrower, LocalDate dueDate, long fine) {
}
