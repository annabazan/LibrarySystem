package pl.library.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LoanTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 3, 1);

    private final Book book = new Book("Refactoring", new Isbn("9780134757599"), 2018);
    private final Reader regular = new RegularReader("CARD-1", "Jan", "Nowak", "jan@example.com");
    private final Reader student =
            new StudentReader("CARD-2", "Ewa", "Kowalska", "ewa@example.com", "S12345");

    @Test
    void loanPeriodDependsOnReaderType() {
        assertThat(borrow(regular, "INV-1").getPeriod().end()).isEqualTo(TODAY.plusDays(14));
        assertThat(borrow(student, "INV-2").getPeriod().end()).isEqualTo(TODAY.plusDays(30));
    }

    @Test
    void refusesLoanAboveLimitUntilCopyIsReturned() {
        Loan first = borrow(regular, "INV-1");
        borrow(regular, "INV-2");
        borrow(regular, "INV-3");

        assertThatThrownBy(() -> borrow(regular, "INV-4")).isInstanceOf(LoanRuleException.class);

        first.returnCopy(TODAY);
        assertThat(regular.canBorrow(TODAY)).isTrue();
    }

    @Test
    void refusesLoanWhenReaderHasOverdueLoan() {
        borrow(regular, "INV-1");

        assertThat(regular.canBorrow(TODAY.plusDays(14))).isTrue();
        assertThat(regular.canBorrow(TODAY.plusDays(15))).isFalse();
    }

    @Test
    void renewsAtMostTwice() {
        Loan loan = borrow(regular, "INV-1");
        loan.renew(TODAY);
        loan.renew(TODAY);

        assertThat(loan.getPeriod().end()).isEqualTo(TODAY.plusDays(42));
        assertThatThrownBy(() -> loan.renew(TODAY)).isInstanceOf(LoanRuleException.class);
    }

    @Test
    void doesNotRenewOverdueLoan() {
        Loan loan = borrow(regular, "INV-1");

        assertThatThrownBy(() -> loan.renew(TODAY.plusDays(15))).isInstanceOf(LoanRuleException.class);
    }

    @Test
    void chargesFeeForEachOverdueDayUntilReturn() {
        Loan loan = borrow(regular, "INV-1");
        assertThat(loan.calculateFee(TODAY.plusDays(14))).isEqualTo(new NoFee());
        assertThat(loan.calculateFee(TODAY.plusDays(17)).amount()).isEqualTo(Money.pln("1.50"));

        loan.returnCopy(TODAY.plusDays(18));

        assertThat(loan.calculateFee(TODAY.plusDays(100)).amount()).isEqualTo(Money.pln("2.00"));
    }

    @Test
    void cannotReturnCopyTwice() {
        Loan loan = borrow(regular, "INV-1");
        loan.returnCopy(TODAY);

        assertThatThrownBy(() -> loan.returnCopy(TODAY)).isInstanceOf(LoanRuleException.class);
    }

    private Loan borrow(Reader reader, String inventoryCode) {
        return reader.borrow(book.addCopy(inventoryCode), TODAY);
    }
}