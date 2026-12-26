package pl.library.service;

import java.time.LocalDate;

/** One notification on the reader account page. */
public record MessageView(LocalDate createdOn, String recipient, String message) {
}