package pl.library.api;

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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class AccountRestTest {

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
    void returnsWholeAccountInOneCall() throws Exception {
        borrowedDaysAgo(20); // 14-day loan, so 6 days overdue

        mvc.perform(get("/api/readers/{id}/account", jan.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Jan Nowak"))
                .andExpect(jsonPath("$.canBorrow").value(false))
                .andExpect(jsonPath("$.totalFees").value(3.00))
                .andExpect(jsonPath("$.currency").value("PLN"))
                .andExpect(jsonPath("$.activeLoans[0].inventoryCode").value("POEAA-1"))
                .andExpect(jsonPath("$.activeLoans[0].borrowedOn").value(LocalDate.now().minusDays(20).toString()));
    }

    @Test
    void returnMovesLoanToHistory() throws Exception {
        Loan loan = borrowedDaysAgo(3);

        mvc.perform(post("/api/loans/{id}/return", loan.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeLoans").isEmpty())
                .andExpect(jsonPath("$.returnedLoans[0].inventoryCode").value("POEAA-1"));
    }

    @Test
    void renewingOverdueLoanGives409() throws Exception {
        Loan loan = borrowedDaysAgo(20);

        mvc.perform(post("/api/loans/{id}/renew", loan.getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Overdue loan cannot be renewed"));
    }

    @Test
    void unknownReaderAndLoanGive404() throws Exception {
        mvc.perform(get("/api/readers/{id}/account", 999_999)).andExpect(status().isNotFound());
        mvc.perform(post("/api/loans/{id}/return", 999_999)).andExpect(status().isNotFound());
    }

    private Loan borrowedDaysAgo(int days) {
        return loans.save(jan.borrow(copy, LocalDate.now().minusDays(days)));
    }
}