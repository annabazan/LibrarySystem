package pl.library.domain;

/** Thrown when an operation would break a borrowing rule. */
public class LoanRuleException extends RuntimeException {

    public LoanRuleException(String message) {
        super(message);
    }
}