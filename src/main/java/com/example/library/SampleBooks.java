package com.example.library;

import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// Adds starter books when the app starts with an empty book table
@Component
public class SampleBooks implements CommandLineRunner {
    private final BookRepository books;
    private final BookService service;
    private final MemberRepository members;

    public SampleBooks(BookRepository books, BookService service, MemberRepository members) {
        this.books = books;
        this.service = service;
        this.members = members;
    }

    @Override
    public void run(String... args) {
        if (members.count() == 0) {
            addMember("Asha", "asha@example.com");
            addMember("Ravi", "ravi@example.com");
        }
        if (books.count() > 0) {
            return;
        }
        List.of(
                new BookRequest("Wings of Fire", "A. P. J. Abdul Kalam", "SAMPLE-001"),
                new BookRequest("The Guide", "R. K. Narayan", "SAMPLE-002"),
                new BookRequest("Godaan", "Munshi Premchand", "SAMPLE-003"),
                new BookRequest("Dune", "Frank Herbert", "SAMPLE-004"),
                new BookRequest("Pride and Prejudice", "Jane Austen", "SAMPLE-005"),
                new BookRequest("To Kill a Mockingbird", "Harper Lee", "SAMPLE-006"),
                new BookRequest("The Alchemist", "Paulo Coelho", "SAMPLE-007"),
                new BookRequest("Clean Code", "Robert C. Martin", "SAMPLE-008")
        ).forEach(service::add);
    }

    private void addMember(String name, String email) {
        Member member = new Member();
        member.setName(name);
        member.setEmail(email);
        members.save(member);
    }
}
