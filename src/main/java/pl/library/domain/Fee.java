package pl.library.domain;

/** Result of a fee calculation. Callers never have to check for null. */
public sealed interface Fee permits OverdueFee, NoFee {

    Money amount();

    boolean isDue();

    String description();
}