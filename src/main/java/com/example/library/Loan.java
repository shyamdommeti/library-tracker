package com.example.library;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Getter
@Setter
public class Loan {
    public static final int FINE_PER_DAY = 5; // rupees

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Book book;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Member member;

    private LocalDate borrowedOn;
    private LocalDate dueDate;
    private LocalDate returnedOn; // null while the book is out
    private long fine;

    public long fineOn(LocalDate date) {
        return Math.max(0, ChronoUnit.DAYS.between(dueDate, date)) * FINE_PER_DAY;
    }
}
