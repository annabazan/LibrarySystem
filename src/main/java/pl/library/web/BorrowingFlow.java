package pl.library.web;

import org.springframework.stereotype.Component;

/**
 * Application Controller: the only place that knows the order of the wizard steps.
 * The web controller asks it where to go next instead of deciding by itself.
 */
@Component
public class BorrowingFlow {

    public enum Step {
        READER("borrow/reader"),
        COPY("borrow/copy"),
        CONFIRM("borrow/confirm");

        private final String view;

        Step(String view) {
            this.view = view;
        }

        /** Template name; the page address is the same with a leading slash. */
        public String view() {
            return view;
        }

        public String redirect() {
            return "redirect:/" + view;
        }
    }

    /** First step that still needs an answer. A step answered earlier is skipped. */
    public Step nextStep(BorrowingWizardState state) {
        if (state.getReaderId() == null) {
            return Step.READER;
        }
        if (state.getCopyId() == null) {
            return Step.COPY;
        }
        return Step.CONFIRM;
    }

    /** Going back is allowed, jumping over an unanswered step is not. */
    public boolean canEnter(Step step, BorrowingWizardState state) {
        return step.compareTo(nextStep(state)) <= 0;
    }
}