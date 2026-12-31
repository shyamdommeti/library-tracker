package com.example.library;

import java.time.LocalDate;

public record LoanView(Long id, String title, String member,
        LocalDate borrowedOn, LocalDate dueDate, LocalDate returnedOn, long fine) {

    static LoanView of(Loan loan) {
        long fine = loan.getReturnedOn() == null ? loan.fineOn(LocalDate.now()) : loan.getFine();
        return new LoanView(loan.getId(), loan.getBook().getTitle(), loan.getMember().getName(),
                loan.getBorrowedOn(), loan.getDueDate(), loan.getReturnedOn(), fine);
    }
}
