package pl.library.domain;

import java.util.Objects;

/** Fee charged for each day after the due date. */
public record OverdueFee(int days, Money dailyRate) implements Fee {

    public OverdueFee {
        Objects.requireNonNull(dailyRate, "dailyRate must not be null");
        if (days <= 0) {
            throw new IllegalArgumentException("days must be positive: " + days);
        }
    }

    @Override
    public Money amount() {
        return dailyRate.times(days);
    }

    @Override
    public boolean isDue() {
        return true;
    }

    @Override
    public String description() {
        return amount() + " (days overdue: " + days + ")";
    }
}