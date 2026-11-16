package pl.library.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyTest {

    @Test
    void equalAmountsWithDifferentScaleAreEqual() {
        assertThat(Money.pln("5")).isEqualTo(Money.pln("5.00"));
    }

    @Test
    void addsAndSubtracts() {
        assertThat(Money.pln("10.50").plus(Money.pln("2.25"))).isEqualTo(Money.pln("12.75"));
        assertThat(Money.pln("10").minus(Money.pln("3.50"))).isEqualTo(Money.pln("6.50"));
    }

    @Test
    void multipliesByDays() {
        assertThat(Money.pln("0.50").times(7)).isEqualTo(Money.pln("3.50"));
    }

    @Test
    void comparesAmounts() {
        assertThat(Money.pln("2").isGreaterThan(Money.pln("1.99"))).isTrue();
        assertThat(Money.zero(Money.PLN).isZero()).isTrue();
    }

    @Test
    void rejectsDifferentCurrencies() {
        Money eur = new Money(BigDecimal.ONE, Currency.getInstance("EUR"));
        assertThatThrownBy(() -> Money.pln("1").plus(eur))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
