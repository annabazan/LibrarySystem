package pl.library.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DateRangeTest {

    private static final LocalDate START = LocalDate.of(2026, 3, 1);
    private static final LocalDate END = LocalDate.of(2026, 3, 31);
    private final DateRange march = new DateRange(START, END);

    @Test
    void rejectsEndBeforeStart() {
        assertThatThrownBy(() -> new DateRange(END, START))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNullDates() {
        assertThatThrownBy(() -> new DateRange(null, END))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new DateRange(START, null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void allowsSingleDayRange() {
        assertThat(new DateRange(START, START).includes(START)).isTrue();
    }

    @Test
    void startingOnAddsDaysToStart() {
        assertThat(DateRange.startingOn(START, 30)).isEqualTo(march);
    }

    @Test
    void includesBoundaryDates() {
        assertThat(march.includes(START)).isTrue();
        assertThat(march.includes(END)).isTrue();
        assertThat(march.includes(LocalDate.of(2026, 3, 15))).isTrue();
    }

    @Test
    void excludesDatesOutsideRange() {
        assertThat(march.includes(START.minusDays(1))).isFalse();
        assertThat(march.includes(END.plusDays(1))).isFalse();
    }

    @Test
    void detectsOverlappingRanges() {
        DateRange overlapping = new DateRange(LocalDate.of(2026, 3, 20), LocalDate.of(2026, 4, 10));
        assertThat(march.overlaps(overlapping)).isTrue();
        assertThat(overlapping.overlaps(march)).isTrue();
    }

    @Test
    void rangesTouchingOnOneDayOverlap() {
        DateRange touching = new DateRange(END, END.plusDays(5));
        assertThat(march.overlaps(touching)).isTrue();
    }

    @Test
    void disjointRangesDoNotOverlap() {
        DateRange april = new DateRange(LocalDate.of(2026, 4, 1), LocalDate.of(2026, 4, 30));
        assertThat(march.overlaps(april)).isFalse();
        assertThat(april.overlaps(march)).isFalse();
    }

    @Test
    void noOverdueDaysUpToEndDate() {
        assertThat(march.daysOverdue(START)).isZero();
        assertThat(march.daysOverdue(END)).isZero();
    }

    @Test
    void countsOverdueDaysAfterEndDate() {
        assertThat(march.daysOverdue(END.plusDays(3))).isEqualTo(3);
    }

    @Test
    void extendByReturnsNewRangeAndKeepsOriginal() {
        DateRange extended = march.extendBy(14);

        assertThat(extended).isEqualTo(new DateRange(START, END.plusDays(14)));
        assertThat(march.end()).isEqualTo(END);
    }

    @Test
    void equalRangesAreEqual() {
        assertThat(new DateRange(START, END)).isEqualTo(march);
        assertThat(new DateRange(START, END)).hasSameHashCodeAs(march);
    }
}
