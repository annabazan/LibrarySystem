package pl.library.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * 
 * DateRange - immutable Value Object representing a closed range of dates [start,end]. Persisted as an Embedded Value.
 */

@Embeddable 
public record DateRange (
    @Column (name = "start_date") LocalDate start,
    @Column (name = "end_date") LocalDate end){

    public DateRange{
        Objects.requireNonNull(start, "start must not be null");
        Objects.requireNonNull(end, "end must not be null");
        if(end.isBefore(start)){
            throw new IllegalArgumentException("end " + end + " is before start " + start);
        }
    }

    public static DateRange startingOn(LocalDate start,int days){
        return new DateRange(start, start.plusDays(days));
    }

    public boolean includes(LocalDate date){
        return !date.isBefore(start) && !date.isAfter(end);
    }

    public boolean overlaps(DateRange other){
        return !other.end.isBefore(start) && !other.start.isAfter(end);
    }

    /** Number of days after the end of the range(0if date is not after end). */
    public long daysOverdue(LocalDate date){
        return date.isAfter(end) ? ChronoUnit.DAYS.between(end, date) : 0;
    }

    public DateRange extendBy(int days){
        return new DateRange(start, end.plusDays(days));
    }

    }

