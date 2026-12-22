package pl.library.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;
import pl.library.TestcontainersConfiguration;
import pl.library.domain.Book;
import pl.library.domain.Copy;
import pl.library.domain.Isbn;
import pl.library.domain.Loan;
import pl.library.domain.LoanRuleException;
import pl.library.domain.Reader;
import pl.library.domain.RegularReader;
import pl.library.repository.BookRepository;
import pl.library.repository.LoanRepository;
import pl.library.repository.ReaderRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class LoanServiceTest {

    @Autowired
    private LoanService loanService;

    @Autowired
    private BookRepository books;

    @Autowired
    private ReaderRepository readers;

    @Autowired
    private LoanRepository loans;

    private Copy copy;
    private Reader jan;
    private Reader ewa;

    @BeforeEach
    void setUp() {
        Book book = new Book("Refactoring", new Isbn("9780134757599"), 2018);
        copy = book.addCopy("INV-1");
        books.save(book);
        jan = readers.save(new RegularReader("CARD-1", "Jan", "Nowak", "jan@example.com"));
        ewa = readers.save(new RegularReader("CARD-2", "Ewa", "Kowalska", "ewa@example.com"));
    }

    @Test
    void borrowCreatesActiveLoan() {
        Loan loan = loanService.borrow(jan.getId(), copy.getId());

        assertThat(loan.isActive()).isTrue();
        assertThat(loans.count()).isEqualTo(1);
    }

    @Test
    void cannotBorrowCopyThatIsAlreadyOnLoan() {
        loanService.borrow(jan.getId(), copy.getId());

        assertThatThrownBy(() -> loanService.borrow(ewa.getId(), copy.getId()))
                .isInstanceOf(LoanRuleException.class)
                .hasMessageContaining("already on loan");
    }

    @Test
    void renewThenReturn() {
        Long loanId = loanService.borrow(jan.getId(), copy.getId()).getId();

        Loan renewed = loanService.renew(loanId);
        assertThat(renewed.getRenewalCount()).isEqualTo(1);

        Loan returned = loanService.returnCopy(loanId);
        assertThat(returned.isActive()).isFalse();
    }
}