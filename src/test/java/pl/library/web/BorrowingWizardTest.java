package pl.library.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import pl.library.TestcontainersConfiguration;
import pl.library.domain.Book;
import pl.library.domain.Copy;
import pl.library.domain.Reader;
import pl.library.domain.RegularReader;
import pl.library.repository.LoanRepository;
import pl.library.repository.ReaderRepository;
import pl.library.service.CatalogService;
import pl.library.service.LoanService;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class BorrowingWizardTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private CatalogService catalogService;

    @Autowired
    private LoanService loanService;

    @Autowired
    private ReaderRepository readers;

    @Autowired
    private LoanRepository loans;

    /** The same session in every request, like one browser. */
    private final MockHttpSession session = new MockHttpSession();

    private Reader jan;
    private Reader ewa;
    private Copy copy;

    @BeforeEach
    void setUp() {
        Book book = catalogService.importBook("9780321127426");
        copy = catalogService.addCopy(book.getId(), "POEAA-1");
        jan = readers.save(new RegularReader("CARD-1", "Jan", "Nowak", "jan@example.com"));
        ewa = readers.save(new RegularReader("CARD-2", "Ewa", "Kowalska", "ewa@example.com"));
    }

    @Test
    void fullWizardCreatesLoan() throws Exception {
        mvc.perform(get("/borrow").session(session)).andExpect(redirectedUrl("/borrow/reader"));
        chooseReader(jan, "/borrow/copy");
        mvc.perform(get("/borrow/copy").session(session))
                .andExpect(content().string(containsString("POEAA-1")));
        mvc.perform(post("/borrow/copy").session(session).param("copyId", copy.getId().toString()))
                .andExpect(redirectedUrl("/borrow/confirm"));
        mvc.perform(get("/borrow/confirm").session(session))
                .andExpect(content().string(containsString("Jan Nowak")));
        confirm("/readers/" + jan.getId());

        assertThat(loans.findAllOfReader(jan.getId())).hasSize(1);

        // The state is gone, so sending the form again does not borrow twice.
        confirm("/borrow/reader");
    }

    @Test
    void startingFromBookPageSkipsCopyStep() throws Exception {
        startWithCopy();
        chooseReader(jan, "/borrow/confirm");
    }

    @Test
    void cannotJumpToConfirmation() throws Exception {
        mvc.perform(get("/borrow/confirm").session(session)).andExpect(redirectedUrl("/borrow/reader"));
    }

    @Test
    void readerWithOverdueLoanIsStopped() throws Exception {
        loans.save(jan.borrow(copy, LocalDate.now().minusDays(20)));

        mvc.perform(post("/borrow/reader").session(session).param("readerId", jan.getId().toString()))
                .andExpect(redirectedUrl("/borrow/reader"))
                .andExpect(flash().attributeExists("error"));
    }

    @Test
    void copyTakenInTheMeantimeLeadsBackToCopyStep() throws Exception {
        startWithCopy();
        chooseReader(jan, "/borrow/confirm");
        loanService.borrow(ewa.getId(), copy.getId());

        mvc.perform(post("/borrow/confirm").session(session))
                .andExpect(redirectedUrl("/borrow/copy"))
                .andExpect(flash().attribute("error", "Copy is already on loan"));
    }

    @Test
    void copyChosenBySomeoneElseIsReservedUntilTheyCancel() throws Exception {
        MockHttpSession otherSession = new MockHttpSession();
        mvc.perform(get("/borrow").session(otherSession).param("copyId", copy.getId().toString()));
        chooseReader(jan, "/borrow/copy");

        mvc.perform(post("/borrow/copy").session(session).param("copyId", copy.getId().toString()))
                .andExpect(redirectedUrl("/borrow/copy"))
                .andExpect(flash().attributeExists("error"));

        mvc.perform(post("/borrow/cancel").session(otherSession));

        mvc.perform(post("/borrow/copy").session(session).param("copyId", copy.getId().toString()))
                .andExpect(redirectedUrl("/borrow/confirm"));
    }
    
    private void startWithCopy() throws Exception {
        mvc.perform(get("/borrow").session(session).param("copyId", copy.getId().toString()))
                .andExpect(redirectedUrl("/borrow/reader"));
    }

    private void chooseReader(Reader reader, String expectedUrl) throws Exception {
        mvc.perform(post("/borrow/reader").session(session).param("readerId", reader.getId().toString()))
                .andExpect(redirectedUrl(expectedUrl));
    }

    private void confirm(String expectedUrl) throws Exception {
        mvc.perform(post("/borrow/confirm").session(session)).andExpect(redirectedUrl(expectedUrl));
    }
}