package pl.library.infrastructure.isbn;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import pl.library.service.isbn.IsbnLookup;

import static org.assertj.core.api.Assertions.assertThat;

/** Plugin: the implementation of IsbnLookup is chosen by configuration only. */
class IsbnLookupPluginTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(StubIsbnLookup.class, OpenLibraryIsbnLookup.class);

    @Test
    void usesStubByDefault() {
        runner.run(context -> {
            assertThat(context).hasSingleBean(IsbnLookup.class);
            assertThat(context.getBean(IsbnLookup.class)).isInstanceOf(StubIsbnLookup.class);
        });
    }

    @Test
    void usesStubWhenConfigured() {
        runner.withPropertyValues("library.isbn.provider=stub").run(context ->
                assertThat(context.getBean(IsbnLookup.class)).isInstanceOf(StubIsbnLookup.class));
    }

    @Test
    void usesOpenLibraryWhenConfigured() {
        runner.withPropertyValues("library.isbn.provider=openlibrary").run(context -> {
            assertThat(context).hasSingleBean(IsbnLookup.class);
            assertThat(context.getBean(IsbnLookup.class)).isInstanceOf(OpenLibraryIsbnLookup.class);
        });
    }
}