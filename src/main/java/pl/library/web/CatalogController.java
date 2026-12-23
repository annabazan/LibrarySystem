package pl.library.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import pl.library.repository.CatalogQuery;
import pl.library.service.CatalogService;

/**
 * Catalogue pages. Spring's DispatcherServlet is the Front Controller:
 * it receives every request and dispatches it to a handler method here.
 * The handler fills the model and names a Thymeleaf template (Template View).
 */
@Controller
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/catalog";
    }

    @GetMapping("/catalog")
    public String list(@RequestParam(required = false) String title,
                       @RequestParam(required = false) String author,
                       @RequestParam(required = false) Integer yearFrom,
                       @RequestParam(required = false) Integer yearTo,
                       @RequestParam(defaultValue = "false") boolean availableOnly,
                       Model model) {
        CatalogQuery query = new CatalogQuery(title, author, yearFrom, yearTo, availableOnly);
        model.addAttribute("query", query);
        model.addAttribute("books", catalogService.browse(query));
        return "catalog/list";
    }

    @GetMapping("/catalog/{id}")
    public String details(@PathVariable Long id, Model model) {
        model.addAttribute("book", catalogService.getDetails(id));
        return "catalog/details";
    }
}