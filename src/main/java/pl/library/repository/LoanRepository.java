package pl.library.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pl.library.domain.Loan;

import java.util.List;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    /** True if the copy has a loan that has not been returned yet. */
    boolean existsByCopyIdAndReturnedOnIsNull(Long copyId);

    /** Loans of one reader, newest first. Fetches copies and books to avoid N+1 queries. */
    @Query("""
            select l from Loan l
            join fetch l.copy c
            join fetch c.book
            where l.reader.id = :readerId
            order by l.period.start desc, l.id desc
            """)
    List<Loan> findAllOfReader(Long readerId);
}