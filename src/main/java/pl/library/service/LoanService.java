package pl.library.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import pl.library.domain.Copy;
import pl.library.domain.Loan;
import pl.library.domain.LoanRuleException;
import pl.library.domain.Reader;
import pl.library.repository.CopyRepository;
import pl.library.repository.LoanRepository;
import pl.library.repository.ReaderRepository;

import java.time.Clock;
import java.time.LocalDate;

/**
 * Service Layer: application boundary for loan use cases.
 * Each public method runs in one transaction; business rules stay in the domain model.
 */
@Service
@Transactional
public class LoanService {

    private final ReaderRepository readers;
    private final CopyRepository copies;
    private final LoanRepository loans;
    private final Clock clock;

    public LoanService(ReaderRepository readers, CopyRepository copies,
                       LoanRepository loans, Clock clock) {
        this.readers = readers;
        this.copies = copies;
        this.loans = loans;
        this.clock = clock;
    }

    public Loan borrow(Long readerId, Long copyId) {
        Reader reader = lockReader(readerId);
        Copy copy = copies.findById(copyId)
                .orElseThrow(() -> new NotFoundException("Copy not found: " + copyId));
        if (loans.existsByCopyIdAndReturnedOnIsNull(copyId)) {
            throw new LoanRuleException("Copy is already on loan");
        }
        return loans.save(reader.borrow(copy, today()));
    }

    public Loan returnCopy(Long loanId) {
        Loan loan = findLoan(loanId);
        lockReader(loan.getReader().getId());
        loan.returnCopy(today());
        return loan; // saved by dirty checking at commit
    }

    public Loan renew(Long loanId) {
        Loan loan = findLoan(loanId);
        lockReader(loan.getReader().getId());
        loan.renew(today());
        return loan;
    }

    /**
     * Optimistic Offline Lock across two requests: the user saw the loan in expectedVersion.
     * If it was changed since then, the operation is rejected.
     */
    public Loan renew(Long loanId, Long expectedVersion) {
        Loan loan = findLoan(loanId);
        if (!loan.getVersion().equals(expectedVersion)) {
            throw new ObjectOptimisticLockingFailureException(Loan.class, loanId);
        }
        return renew(loanId);
    }

    private Loan findLoan(Long loanId) {
        return loans.findById(loanId)
                .orElseThrow(() -> new NotFoundException("Loan not found: " + loanId));
    }

    /** Coarse-Grained Lock: every change of a loan also raises the version of its reader. */
    private Reader lockReader(Long readerId) {
        return readers.findAndLockWithLoans(readerId)
                .orElseThrow(() -> new NotFoundException("Reader not found: " + readerId));
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }
}