package pl.library.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.library.domain.Loan;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    /** True if the copy has a loan that has not been returned yet. */
    boolean existsByCopyIdAndReturnedOnIsNull(Long copyId);
}