package pl.library.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SpecialCaseTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 3, 1);

    @Test
    void noFeeBehavesLikeFeeWithZeroAmount() {
        Fee fee = new NoFee();

        assertThat(fee.isDue()).isFalse();
        assertThat(fee.amount()).isEqualTo(Money.pln("0"));
        assertThat(fee.description()).isEqualTo("No fee");
    }

    @Test
    void overdueFeeMultipliesDailyRate() {
        Fee fee = new OverdueFee(3, Money.pln("0.50"));

        assertThat(fee.isDue()).isTrue();
        assertThat(fee.amount()).isEqualTo(Money.pln("1.50"));
    }

    @Test
    void guestCanBeUsedLikeReaderButCannotBorrow() {
        Reader guest = new GuestReader();
        Copy copy = new Book("Refactoring", new Isbn("9780134757599"), 2018).addCopy("INV-1");

        assertThat(guest.getFullName()).isEqualTo("Guest");
        assertThat(guest.getLoans()).isEmpty();
        assertThat(guest.canBorrow(TODAY)).isFalse();
        assertThatThrownBy(() -> guest.borrow(copy, TODAY)).isInstanceOf(LoanRuleException.class);
    }
}