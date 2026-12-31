package com.example.library;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class LoanTest {
    @Test
    void chargesOnlyForLateDays() {
        Loan loan = new Loan();
        loan.setDueDate(LocalDate.of(2027, 1, 14));

        assertEquals(0, loan.fineOn(LocalDate.of(2027, 1, 14)));
        assertEquals(15, loan.fineOn(LocalDate.of(2027, 1, 17)));
    }
}
