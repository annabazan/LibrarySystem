package pl.library.service;

/** A copy the reader can pick in the borrowing wizard. */
public record CopyOption(Long id, String title, String inventoryCode) {
}