package pl.library.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import pl.library.TestcontainersConfiguration;
import pl.library.domain.Reader;
import pl.library.domain.RegularReader;
import pl.library.domain.StudentReader;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
class ReaderRepositoryTest {

    @Autowired
    private ReaderRepository readers;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void restoresConcreteReaderTypeWithItsLimits() {
        readers.save(new RegularReader("CARD-1", "Jan", "Nowak", "jan@example.com"));
        readers.save(new StudentReader("CARD-2", "Ewa", "Kowalska", "ewa@example.com", "S12345"));
        readers.flush();
        entityManager.clear();

        Reader regular = readers.findByCardNumber("CARD-1").orElseThrow();
        Reader student = readers.findByCardNumber("CARD-2").orElseThrow();

        assertThat(regular).isInstanceOf(RegularReader.class);
        assertThat(regular.maxActiveLoans()).isEqualTo(3);
        assertThat(student).isInstanceOf(StudentReader.class);
        assertThat(student.maxActiveLoans()).isEqualTo(5);
        assertThat(student.loanPeriodDays()).isEqualTo(30);
    }
}