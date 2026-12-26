package pl.library.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.library.service.OverdueFeeScript;

/** Runs the nightly job on demand, e.g. during a presentation. */
@Controller
public class FeeController {

    private final OverdueFeeScript overdueFeeScript;

    public FeeController(OverdueFeeScript overdueFeeScript) {
        this.overdueFeeScript = overdueFeeScript;
    }

    @PostMapping("/fees/calculate")
    public String calculate(RedirectAttributes redirect) {
        int count = overdueFeeScript.calculateFees();
        redirect.addFlashAttribute("message", "Fees calculated, overdue loans: " + count);
        return "redirect:/readers";
    }
}