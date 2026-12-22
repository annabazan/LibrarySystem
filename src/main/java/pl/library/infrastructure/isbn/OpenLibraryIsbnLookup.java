package pl.library.infrastructure.isbn;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import pl.library.domain.Isbn;
import pl.library.service.isbn.BookMetadata;
import pl.library.service.isbn.IsbnLookup;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Gateway to the Open Library Books API.
 * The only class that knows the HTTP details and the JSON format of Open Library;
 * it translates the response into BookMetadata.
 */
@Component
@ConditionalOnProperty(name = "library.isbn.provider", havingValue = "openlibrary")
public class OpenLibraryIsbnLookup implements IsbnLookup {

    private static final Logger log = LoggerFactory.getLogger(OpenLibraryIsbnLookup.class);
    private static final Pattern YEAR = Pattern.compile("\\b(\\d{4})\\b");

    private final RestClient restClient;

    @Autowired
    public OpenLibraryIsbnLookup(
            @Value("${library.isbn.openlibrary.base-url:https://openlibrary.org}") String baseUrl) {
        this(RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactoryWithTimeouts())
                .build());
    }

    /** For tests: lets a mock server be bound to the client. */
    OpenLibraryIsbnLookup(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public Optional<BookMetadata> findByIsbn(Isbn isbn) {
        String key = "ISBN:" + isbn.value();
        try {
            Map<String, OpenLibraryBook> response = restClient.get()
                    .uri(uri -> uri.path("/api/books")
                            .queryParam("bibkeys", key)
                            .queryParam("format", "json")
                            .queryParam("jscmd", "data")
                            .build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, OpenLibraryBook>>() {});
            if (response == null || !response.containsKey(key)) {
                return Optional.empty();
            }
            return Optional.of(toMetadata(response.get(key)));
        } catch (RestClientException e) {
            log.warn("Open Library lookup failed for {}: {}", isbn, e.getMessage());
            return Optional.empty();
        }
    }

    private static BookMetadata toMetadata(OpenLibraryBook book) {
        return new BookMetadata(
                book.title(),
                names(book.authors()),
                names(book.publishers()).stream().findFirst().orElse(null),
                parseYear(book.publish_date()),
                book.number_of_pages());
    }

    private static List<String> names(List<Named> items) {
        return items == null ? List.of() : items.stream().map(Named::name).toList();
    }

    /** Open Library dates look like "2002" or "November 5, 2002". */
    private static Integer parseYear(String publishDate) {
        if (publishDate == null) {
            return null;
        }
        Matcher matcher = YEAR.matcher(publishDate);
        return matcher.find() ? Integer.valueOf(matcher.group(1)) : null;
    }

    private static SimpleClientHttpRequestFactory requestFactoryWithTimeouts() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(5));
        return factory;
    }

    /** Shape of the Open Library JSON; component names match the JSON keys. */
    record OpenLibraryBook(String title, List<Named> authors, List<Named> publishers,
                           String publish_date, Integer number_of_pages) {
    }

    record Named(String name) {
    }
}