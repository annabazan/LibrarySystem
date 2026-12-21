package pl.library.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.library.domain.Loan;

public interface LoanRepository extends JpaRepository<Loan, Long> {
}