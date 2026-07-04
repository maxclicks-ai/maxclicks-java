package ai.maxclicks.models;

/** The Stripe-shaped error object, as embedded in per-item batch results. */
public record ApiErrorBody(String type, String code, String message) {}
