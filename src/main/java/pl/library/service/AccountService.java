package pl.library.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.library.domain.Loan;
import pl.library.domain.Money;
import pl.library.domain.Reader;
import pl.library.repository.LoanRepository;
import pl.library.repository.NotificationRepository;
import pl.library.repository.ReaderRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/** Service Layer: read-only view of a reader's loans and fees. */
@Service
@Transactional(readOnly = true)
public class AccountService {

    private final ReaderRepository readers;
    private final LoanRepository loans;
    private final NotificationRepository notifications;
    private final Clock clock;

    public AccountService(ReaderRepository readers, LoanRepository loans,
                          NotificationRepository notifications, Clock clock) {
        this.readers = readers;
        this.loans = loans;
        this.notifications = notifications;
        this.clock = clock;
    }

    public List<ReaderSummary> listReaders() {
        return readers.findAll(Sort.by("cardNumber")).stream()
                .map(reader -> new ReaderSummary(reader.getId(), reader.getCardNumber(), reader.getFullName()))
                .toList();
    }

    public AccountView getAccount(Long readerId) {
        Reader reader = findReader(readerId);
        LocalDate today = LocalDate.now(clock);
        List<Loan> all = loans.findAllOfReader(readerId);

        // NoFee is a Special Case, so there is no null check here.
        Money totalFees = all.stream()
                .map(loan -> loan.calculateFee(today).amount())
                .reduce(Money.zero(Money.PLN), Money::plus);

        return new AccountView(
                reader.getId(),
                reader.getFullName(),
                reader.getCardNumber(),
                reader.maxActiveLoans(),
                reader.canBorrow(today),
                totalFees,
                all.stream().filter(Loan::isActive).map(loan -> toView(loan, today)).toList(),
                all.stream().filter(loan -> !loan.isActive()).map(loan -> toView(loan, today)).toList());
    }

    /** Notifications of the reader, newest first. */
    public List<MessageView> listMessages(Long readerId) {
        return notifications.findByReaderOrderByCreatedOnDesc(findReader(readerId)).stream()
                .map(n -> new MessageView(n.getCreatedOn(), n.recipient(), n.getMessage()))
                .toList();
    }

    private Reader findReader(Long readerId) {
        return readers.findById(readerId)
                .orElseThrow(() -> new NotFoundException("Reader not found: " + readerId));
    }

    private static AccountView.LoanView toView(Loan loan, LocalDate today) {
        return new AccountView.LoanView(
                loan.getId(),
                loan.getVersion(),
                loan.getCopy().getBook().getTitle(),
                loan.getCopy().getInventoryCode(),
                loan.getPeriod().start(),
                loan.getPeriod().end(),
                loan.getReturnedOn(),
                loan.getRenewalCount(),
                loan.isOverdue(today),
                loan.calculateFee(today).description());
    }
}