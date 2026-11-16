package pl.library.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class IsbnTest {

    @Test
    void acceptsValidIsbn13() {
        assertThat(new Isbn("9780321127426").value()).isEqualTo("9780321127426");
    }

    @Test
    void stripsHyphensAndSpaces() {
        assertThat(new Isbn("978-0-321-12742-6")).isEqualTo(new Isbn("9780321127426"));
        assertThat(new Isbn("978 0 321 12742 6")).isEqualTo(new Isbn("9780321127426"));
    }

    @Test
    void rejectsWrongChecksum() {
        assertThatThrownBy(() -> new Isbn("9780321127427"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsWrongLengthOrCharacters() {
        assertThatThrownBy(() -> new Isbn("978032112742")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Isbn("97803211274AB")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Isbn(null)).isInstanceOf(NullPointerException.class);
    }
}
