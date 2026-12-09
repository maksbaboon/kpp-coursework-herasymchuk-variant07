package com.waste.server.service;

public class PriorityCalculator {

    public static void validateFactor(double value, String factorName) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0.0 || value > 100.0) {
            throw new IllegalArgumentException(
                "Фактор '" + factorName + "' повинен бути в межах від 0 до 100, отримано: " + value
            );
        }
    }

    public static double calculate(double fillLevel, double sanitaryRisk, double overdueScore) {
        validateFactor(fillLevel, "Рівень заповнення (F1)");
        validateFactor(sanitaryRisk, "Санітарний ризик (F2)");
        validateFactor(overdueScore, "Прострочення (F3)");

        double raw = 0.40 * fillLevel + 0.35 * sanitaryRisk + 0.25 * overdueScore;
        return Math.round(raw * 100.0) / 100.0;
    }
}