package com.example.library;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    Optional<Loan> findByBookIdAndReturnedOnIsNull(Long bookId);

    @EntityGraph(attributePaths = "member")
    List<Loan> findByBookIdInAndReturnedOnIsNull(List<Long> bookIds);

    @EntityGraph(attributePaths = {"book", "member"})
    Page<Loan> findAllBy(Pageable pageable);

    boolean existsByBookId(Long bookId);
}
