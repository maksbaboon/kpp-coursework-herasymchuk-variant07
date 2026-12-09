package com.waste.server.model;

public enum RequestState {
    CREATED("СТВОРЕНО"),
    PLANNED("ЗАПЛАНОВАНО"),
    IN_PROGRESS("ВИКОНУЄТЬСЯ"),
    COMPLETED("ВИКОНАНО");

    private final String displayName;

    RequestState(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static RequestState fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Стан заявки не може бути порожнім");
        }
        try {
            return RequestState.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Невідомий стан заявки: " + value);
        }
    }
}