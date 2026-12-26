package pl.library.service;

/** One row of the reader list. */
public record ReaderSummary(Long id, String cardNumber, String fullName) {
}