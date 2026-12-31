package com.example.library;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.OptimisticLockingFailureException;

@SpringBootTest
class VersionTest {
    @Autowired BookRepository books;

    @Test
    void secondStaleUpdateFails() {
        Book book = new Book();
        book.setTitle("Test");
        book.setAuthor("Test");
        book.setIsbn("VERSION-TEST");
        Long id = books.save(book).getId();

        Book first = books.findById(id).orElseThrow();
        Book second = books.findById(id).orElseThrow();
        first.setBorrowed(true);
        books.saveAndFlush(first);
        second.setBorrowed(true);

        assertThrows(OptimisticLockingFailureException.class, () -> books.saveAndFlush(second));
        books.deleteById(id);
    }
}
