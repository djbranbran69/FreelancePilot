package com.freelancepilot.domain.exception;

public class PlanLimitReachedException extends DomainException {
    public PlanLimitReachedException(String message) {
        super(message);
    }
}
