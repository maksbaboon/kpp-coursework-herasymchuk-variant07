package com.waste.server.service;

import com.waste.server.model.RequestState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidationTest {

    @Test
    void parseValidRequestStateIgnoreCase() {
        assertEquals(RequestState.PLANNED, RequestState.fromString("planned"));
        assertEquals(RequestState.IN_PROGRESS, RequestState.fromString("IN_PROGRESS"));
    }

    @Test
    void rejectUnknownRequestState() {
        assertThrows(IllegalArgumentException.class, () -> RequestState.fromString("CANCELLED"));
        assertThrows(IllegalArgumentException.class, () -> RequestState.fromString(""));
    }

    @Test
    void calculateHighPriorityCase() {
        double index = PriorityCalculator.calculate(95.0, 90.0, 80.0);
        // 0.40 * 95 + 0.35 * 90 + 0.25 * 80 = 38.0 + 31.5 + 20.0 = 89.5
        assertEquals(89.5, index, 0.001);
    }

    @Test
    void calculateLowPriorityCase() {
        double index = PriorityCalculator.calculate(10.0, 20.0, 0.0);
        // 0.40 * 10 + 0.35 * 20 + 0.25 * 0 = 4.0 + 7.0 + 0.0 = 11.0
        assertEquals(11.0, index, 0.001);
    }

    @Test
    void rejectNaNInFirstFactor() {
        assertThrows(IllegalArgumentException.class, () -> PriorityCalculator.calculate(Double.NaN, 40.0, 40.0));
    }
}