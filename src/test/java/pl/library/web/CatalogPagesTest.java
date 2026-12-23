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
import pl.library.service.CatalogService;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class CatalogPagesTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private CatalogService catalogService;

    private Book poeaa;

    @BeforeEach
    void setUp() {
        poeaa = catalogService.importBook("9780321127426");
        catalogService.addCopy(poeaa.getId(), "POEAA-1");
        catalogService.importBook("9780132350884");
    }

    @Test
    void rootRedirectsToCatalogue() throws Exception {
        mvc.perform(get("/"))
                .andExpect(redirectedUrl("/catalog"));
    }

    @Test
    void catalogueListsBooks() throws Exception {
        mvc.perform(get("/catalog"))
                .andExpect(status().isOk())
                .andExpect(view().name("catalog/list"))
                .andExpect(content().string(containsString("Patterns of Enterprise Application Architecture")))
                .andExpect(content().string(containsString("Clean Code")));
    }

    @Test
    void catalogueFiltersByAuthor() throws Exception {
        mvc.perform(get("/catalog").param("author", "fowler"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Patterns of Enterprise Application Architecture")))
                .andExpect(content().string(not(containsString("Clean Code"))));
    }

    @Test
    void detailsPageShowsMetadataAndCopies() throws Exception {
        mvc.perform(get("/catalog/{id}", poeaa.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("catalog/details"))
                .andExpect(content().string(containsString("Addison-Wesley")))
                .andExpect(content().string(containsString("POEAA-1")))
                .andExpect(content().string(containsString("available")));
    }

    @Test
    void unknownBookGives404() throws Exception {
        mvc.perform(get("/catalog/{id}", 999_999))
                .andExpect(status().isNotFound());
    }
}