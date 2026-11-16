package pl.library.domain;

import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Value Object representing a validated ISBN-13 number.
 */
@Embeddable
public record Isbn(String value) {

    public Isbn {
        Objects.requireNonNull(value, "value must not be null");
        value = value.replaceAll(" ", "");
        value = value.replaceAll("-", "");
        if(!value.matches("\\d{13}")){
            throw new IllegalArgumentException("ISBN must have 13 digits: "+ value);
        }
        if(!hasValidChecksum(value)){
            throw new IllegalArgumentException("Wrong checksum");
        }
    }

    private static boolean hasValidChecksum(String digits){
        int sum = 0;
        for(int i=0; i< digits.length(); i++){
            int digit = digits.charAt(i)-'0';
            int weight = i % 2 == 0 ? 1 : 3;
            sum += weight * digit;
        }
        return sum % 10 == 0;
    }

    @Override
    public String toString() {
        return value;
    }
}
