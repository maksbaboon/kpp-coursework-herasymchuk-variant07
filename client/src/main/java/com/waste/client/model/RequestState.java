package com.waste.client.model;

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

    @Override
    public String toString() {
        return name() + " (" + displayName + ")";
    }
}