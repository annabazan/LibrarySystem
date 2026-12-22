package pl.library.infrastructure.isbn;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import pl.library.domain.Isbn;
import pl.library.service.isbn.BookMetadata;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class OpenLibraryIsbnLookupTest {

    private static final String RESPONSE = """
            {
              "ISBN:9780321127426": {
                "title": "Patterns of Enterprise Application Architecture",
                "authors": [ { "name": "Martin Fowler", "url": "https://openlibrary.org/authors/OL1A" } ],
                "publishers": [ { "name": "Addison-Wesley" } ],
                "publish_date": "November 5, 2002",
                "number_of_pages": 533,
                "ignored_field": "anything"
              }
            }
            """;

    private MockRestServiceServer server;
    private OpenLibraryIsbnLookup lookup;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("https://openlibrary.org");
        server = MockRestServiceServer.bindTo(builder).build();
        lookup = new OpenLibraryIsbnLookup(builder.build());
    }

    @Test
    void translatesOpenLibraryResponseToMetadata() {
        server.expect(requestTo(containsString("bibkeys=ISBN:9780321127426")))
                .andRespond(withSuccess(RESPONSE, MediaType.APPLICATION_JSON));

        BookMetadata metadata = lookup.findByIsbn(new Isbn("9780321127426")).orElseThrow();

        assertThat(metadata.title()).isEqualTo("Patterns of Enterprise Application Architecture");
        assertThat(metadata.authors()).containsExactly("Martin Fowler");
        assertThat(metadata.publisher()).isEqualTo("Addison-Wesley");
        assertThat(metadata.publishYear()).isEqualTo(2002);
        assertThat(metadata.numberOfPages()).isEqualTo(533);
        server.verify();
    }

    @Test
    void returnsEmptyWhenBookIsUnknown() {
        server.expect(requestTo(containsString("bibkeys=ISBN:9780000000002")))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        assertThat(lookup.findByIsbn(new Isbn("9780000000002"))).isEmpty();
    }

    @Test
    void returnsEmptyWhenServiceFails() {
        server.expect(requestTo(containsString("bibkeys=")))
                .andRespond(withServerError());

        assertThat(lookup.findByIsbn(new Isbn("9780321127426"))).isEmpty();
    }
}