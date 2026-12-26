package pl.library.web;

import org.junit.jupiter.api.Test;
import pl.library.web.BorrowingFlow.Step;

import static org.assertj.core.api.Assertions.assertThat;

/** The Application Controller has no Spring dependencies, so it is tested without the web layer. */
class BorrowingFlowTest {

    private final BorrowingFlow flow = new BorrowingFlow();
    private final BorrowingWizardState state = new BorrowingWizardState();

    @Test
    void leadsThroughAllSteps() {
        assertThat(flow.nextStep(state)).isEqualTo(Step.READER);
        state.chooseReader(1L);
        assertThat(flow.nextStep(state)).isEqualTo(Step.COPY);
        state.chooseCopy(2L);
        assertThat(flow.nextStep(state)).isEqualTo(Step.CONFIRM);
    }

    @Test
    void skipsCopyStepWhenCopyIsAlreadyChosen() {
        state.chooseCopy(2L);
        state.chooseReader(1L);

        assertThat(flow.nextStep(state)).isEqualTo(Step.CONFIRM);
    }

    @Test
    void allowsGoingBackButNotJumpingAhead() {
        state.chooseReader(1L);

        assertThat(flow.canEnter(Step.READER, state)).isTrue();
        assertThat(flow.canEnter(Step.COPY, state)).isTrue();
        assertThat(flow.canEnter(Step.CONFIRM, state)).isFalse();
    }
}