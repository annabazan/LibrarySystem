package pl.library.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pl.library.domain.Book;
import pl.library.domain.Copy;
import pl.library.domain.Reader;
import pl.library.domain.RegularReader;
import pl.library.domain.StudentReader;
import pl.library.repository.BookRepository;
import pl.library.repository.LoanRepository;
import pl.library.repository.ReaderRepository;
import pl.library.service.CatalogService;

import java.time.Clock;
import java.time.LocalDate;

/** Fills an empty database with sample books, readers and loans. Active only with the "demo" profile. */
@Component
@Profile("demo")
public class DemoDataLoader implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataLoader.class);

    private final CatalogService catalog;
    private final BookRepository books;
    private final ReaderRepository readers;
    private final LoanRepository loans;
    private final Clock clock;

    public DemoDataLoader(CatalogService catalog, BookRepository books, ReaderRepository readers,
                          LoanRepository loans, Clock clock) {
        this.catalog = catalog;
        this.books = books;
        this.readers = readers;
        this.loans = loans;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (books.count() > 0) {
            log.info("Demo data already present, skipping");
            return;
        }
        LocalDate today = LocalDate.now(clock);

        Book poeaa = catalog.importBook("9780321127426");
        Book refactoring = catalog.importBook("9780134757599");
        Book gof = catalog.importBook("9780201633610");
        Book cleanCode = catalog.importBook("9780132350884");

        catalog.addCopy(poeaa.getId(), "POEAA-1");
        catalog.addCopy(poeaa.getId(), "POEAA-2");
        Copy refactoringCopy = catalog.addCopy(refactoring.getId(), "REF-1");
        Copy gofCopy = catalog.addCopy(gof.getId(), "GOF-1");
        catalog.addCopy(gof.getId(), "GOF-2");
        catalog.addCopy(cleanCode.getId(), "CLEAN-1");

        Reader jan = readers.save(new RegularReader("CARD-001", "Jan", "Nowak", "jan@example.com"));
        Reader ewa = readers.save(new StudentReader("CARD-002", "Ewa", "Kowalska", "ewa@example.com", "S12345"));

        // Jan has a current loan; Ewa has an overdue one (student period is 30 days),
        // so the domain rules will not let her borrow more until she returns it.
        loans.save(jan.borrow(refactoringCopy, today.minusDays(3)));
        loans.save(ewa.borrow(gofCopy, today.minusDays(40)));

        log.info("Demo data loaded: 4 books, 6 copies, 2 readers, 2 loans");
    }
}