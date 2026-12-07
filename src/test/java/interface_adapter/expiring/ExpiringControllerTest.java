package interface_adapter.expiring;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.expiring.ExpiringInputBoundary;
import use_case.expiring.ExpiringInputData;

import static org.junit.jupiter.api.Assertions.*;

class ExpiringControllerTest {

    private RecordingInteractor interactor;
    private ExpiringController controller;

    @BeforeEach
    void setUp() {
        interactor = new RecordingInteractor();
        controller = new ExpiringController(interactor);
    }

    @Test
    void testExecuteDelegatesToInteractor() {
        controller.execute();

        assertEquals(1, interactor.executeCount);
    }

    private static class RecordingInteractor implements ExpiringInputBoundary {

        private int executeCount;

        @Override
        public void execute(ExpiringInputData inputData) {
            executeCount++;
        }
    }
}