package com.example.library;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional
public class BookService {
    private static final int LOAN_DAYS = 14;
    private final BookRepository books;
    private final MemberRepository members;
    private final LoanRepository loans;

    public PageResult<BookView> search(String q, int page, int size) {
        Page<Book> result = books.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(
                q, q, pageOf(page, size, Sort.by("title", "id")));
        List<Long> ids = result.map(Book::getId).getContent();
        Map<Long, Loan> active = loans.findByBookIdInAndReturnedOnIsNull(ids).stream()
                .collect(Collectors.toMap(loan -> loan.getBook().getId(), Function.identity()));
        List<BookView> items = result.getContent().stream()
                .map(book -> view(book, active.get(book.getId())))
                .toList();
        return new PageResult<>(items, result.getNumber(), result.getTotalPages());
    }

    public BookView add(BookRequest request) {
        String isbn = request.isbn().trim();
        if (books.existsByIsbn(isbn)) {
            throw error(HttpStatus.CONFLICT, "A book with this ISBN already exists");
        }
        Book book = new Book();
        book.setTitle(request.title().trim());
        book.setAuthor(request.author().trim());
        book.setIsbn(isbn);
        return view(books.save(book), null);
    }

    public LoanView borrow(Long bookId, Long memberId) {
        Book book = find(bookId);
        if (book.isBorrowed()) {
            throw error(HttpStatus.CONFLICT, "Book is already borrowed");
        }
        Member member = members.findById(memberId)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Member not found"));
        book.setBorrowed(true);
        Loan loan = new Loan();
        loan.setBook(book);
        loan.setMember(member);
        loan.setBorrowedOn(LocalDate.now());
        loan.setDueDate(LocalDate.now().plusDays(LOAN_DAYS));
        return LoanView.of(loans.save(loan));
    }

    public LoanView giveBack(Long bookId) {
        Book book = find(bookId);
        Loan loan = loans.findByBookIdAndReturnedOnIsNull(bookId)
                .orElseThrow(() -> error(HttpStatus.CONFLICT, "Book is not borrowed"));
        loan.setReturnedOn(LocalDate.now());
        loan.setFine(loan.fineOn(loan.getReturnedOn()));
        book.setBorrowed(false);
        return LoanView.of(loan);
    }

    public void delete(Long id) {
        Book book = find(id);
        if (loans.existsByBookId(id)) {
            throw error(HttpStatus.CONFLICT, "Cannot delete a book that has loan history");
        }
        books.delete(book);
    }

    public PageResult<LoanView> history(int page, int size) {
        Page<Loan> result = loans.findAllBy(pageOf(page, size, Sort.by(Sort.Direction.DESC, "id")));
        return new PageResult<>(result.getContent().stream().map(LoanView::of).toList(),
                result.getNumber(), result.getTotalPages());
    }

    private PageRequest pageOf(int page, int size, Sort sort) {
        return PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), sort);
    }

    private BookView view(Book book, Loan loan) {
        return new BookView(book.getId(), book.getTitle(), book.getAuthor(), book.getIsbn(),
                loan == null ? null : loan.getMember().getName(),
                loan == null ? null : loan.getDueDate(),
                loan == null ? 0 : loan.fineOn(LocalDate.now()));
    }

    private Book find(Long id) {
        return books.findById(id).orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Book not found"));
    }

    private static ResponseStatusException error(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }
}
