package pl.library.domain;

/** Special Case: a loan without any fee. */
public record NoFee() implements Fee {

    @Override
    public Money amount() {
        return Money.zero(Money.PLN);
    }

    @Override
    public boolean isDue() {
        return false;
    }

    @Override
    public String description() {
        return "No fee";
    }
}