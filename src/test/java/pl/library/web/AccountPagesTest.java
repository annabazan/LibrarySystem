package pl.library.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import pl.library.TestcontainersConfiguration;
import pl.library.domain.Book;
import pl.library.domain.Copy;
import pl.library.domain.Loan;
import pl.library.domain.Reader;
import pl.library.domain.RegularReader;
import pl.library.repository.LoanRepository;
import pl.library.repository.ReaderRepository;
import pl.library.service.CatalogService;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class AccountPagesTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private CatalogService catalogService;

    @Autowired
    private ReaderRepository readers;

    @Autowired
    private LoanRepository loans;

    private Reader jan;
    private Copy copy;

    @BeforeEach
    void setUp() {
        Book book = catalogService.importBook("9780321127426");
        copy = catalogService.addCopy(book.getId(), "POEAA-1");
        jan = readers.save(new RegularReader("CARD-1", "Jan", "Nowak", "jan@example.com"));
    }

    @Test
    void accountShowsOverdueLoanWithFee() throws Exception {
        borrowedDaysAgo(20); // 14-day loan, so 6 days overdue

        mvc.perform(get("/readers/{id}", jan.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("POEAA-1")))
                .andExpect(content().string(containsString("3.00 PLN")));
    }

    @Test
    void returnButtonClosesLoan() throws Exception {
        Loan loan = borrowedDaysAgo(3);

        mvc.perform(post("/readers/{r}/loans/{l}/return", jan.getId(), loan.getId()))
                .andExpect(redirectedUrl("/readers/" + jan.getId()))
                .andExpect(flash().attribute("message", "Book returned"));

        assertThat(loan.isActive()).isFalse();
    }

    @Test
    void renewButtonExtendsLoan() throws Exception {
        Loan loan = borrowedDaysAgo(3);

        mvc.perform(post("/readers/{r}/loans/{l}/renew", jan.getId(), loan.getId())
                        .param("version", loan.getVersion().toString()))
                .andExpect(redirectedUrl("/readers/" + jan.getId()));

        assertThat(loan.getRenewalCount()).isEqualTo(1);
    }

    @Test
    void renewingOverdueLoanShowsError() throws Exception {
        Loan loan = borrowedDaysAgo(20);

        mvc.perform(post("/readers/{r}/loans/{l}/renew", jan.getId(), loan.getId())
                        .param("version", loan.getVersion().toString()))
                .andExpect(redirectedUrl("/readers/" + jan.getId()))
                .andExpect(flash().attribute("error", "Overdue loan cannot be renewed"));
    }

    @Test
    void renewingFromOutdatedPageShowsError() throws Exception {
        Loan loan = borrowedDaysAgo(3);

        mvc.perform(post("/readers/{r}/loans/{l}/renew", jan.getId(), loan.getId())
                        .param("version", "999"))
                .andExpect(redirectedUrl("/readers/" + jan.getId()))
                .andExpect(flash().attributeExists("error"));

        assertThat(loan.getRenewalCount()).isZero();
    }

    @Test
    void unknownReaderGives404() throws Exception {
        mvc.perform(get("/readers/{id}", 999_999))
                .andExpect(status().isNotFound());
    }

    private Loan borrowedDaysAgo(int days) {
        return loans.save(jan.borrow(copy, LocalDate.now().minusDays(days)));
    }
}