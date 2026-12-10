package com.waste.server.service;

import com.waste.server.model.RequestState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RemovalRequestLifecycleTest {

    @Test
    void allowedForwardTransitions() {
        assertTrue(RemovalRequestService.isAllowedTransition(RequestState.CREATED, RequestState.PLANNED));
        assertTrue(RemovalRequestService.isAllowedTransition(RequestState.PLANNED, RequestState.IN_PROGRESS));
        assertTrue(RemovalRequestService.isAllowedTransition(RequestState.IN_PROGRESS, RequestState.COMPLETED));
    }

    @Test
    void forbiddenSkipAndBackwardTransitions() {
        assertFalse(RemovalRequestService.isAllowedTransition(RequestState.CREATED, RequestState.COMPLETED));
        assertFalse(RemovalRequestService.isAllowedTransition(RequestState.CREATED, RequestState.IN_PROGRESS));
        assertFalse(RemovalRequestService.isAllowedTransition(RequestState.COMPLETED, RequestState.CREATED));
        assertFalse(RemovalRequestService.isAllowedTransition(RequestState.IN_PROGRESS, RequestState.PLANNED));
        assertFalse(RemovalRequestService.isAllowedTransition(null, RequestState.PLANNED));
    }
}