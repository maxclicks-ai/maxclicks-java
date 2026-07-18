package ai.maxclicks.models;

import java.util.List;

/**
 * The Stripe-shaped error object, as embedded in per-item batch results. {@code issues}
 * is present only for validation-gate failures that report more than one problem at once.
 */
public record ApiErrorBody(String type, String code, String message, List<String> issues) {}
