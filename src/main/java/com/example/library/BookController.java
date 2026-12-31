package com.example.library;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BookController {
    private final BookService service;

    @GetMapping("/books")
    public PageResult<BookView> list(@RequestParam(name = "q", defaultValue = "") String q,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "5") int size) {
        return service.search(q, page, size);
    }

    @PostMapping("/books")
    @ResponseStatus(HttpStatus.CREATED)
    public BookView add(@Valid @RequestBody BookRequest request) {
        return service.add(request);
    }

    @PostMapping("/books/{id}/borrow")
    public LoanView borrow(@PathVariable("id") Long id, @Valid @RequestBody BorrowRequest request) {
        return service.borrow(id, request.memberId());
    }

    @PostMapping("/books/{id}/return")
    public LoanView giveBack(@PathVariable("id") Long id) {
        return service.giveBack(id);
    }

    @DeleteMapping("/books/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        service.delete(id);
    }

    @GetMapping("/loans")
    public PageResult<LoanView> history(@RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "5") int size) {
        return service.history(page, size);
    }
}
