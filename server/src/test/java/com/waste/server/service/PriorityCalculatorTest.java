package com.waste.server.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PriorityCalculatorTest {

    @Test
    void calculateNormalValues() {
        double result = PriorityCalculator.calculate(85.0, 70.0, 40.0);
        // 0.40 * 85 + 0.35 * 70 + 0.25 * 40 = 34.0 + 24.5 + 10.0 = 68.5
        assertEquals(68.5, result, 0.001);
    }

    @Test
    void calculateBoundaryValues() {
        assertEquals(0.0, PriorityCalculator.calculate(0.0, 0.0, 0.0), 0.001);
        assertEquals(100.0, PriorityCalculator.calculate(100.0, 100.0, 100.0), 0.001);
    }

    @Test
    void rejectOutOfRangeFactors() {
        assertThrows(IllegalArgumentException.class, () -> PriorityCalculator.calculate(-1.0, 50.0, 50.0));
        assertThrows(IllegalArgumentException.class, () -> PriorityCalculator.calculate(50.0, 101.0, 50.0));
        assertThrows(IllegalArgumentException.class, () -> PriorityCalculator.calculate(50.0, 50.0, Double.NaN));
    }
}