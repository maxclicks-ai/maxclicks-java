package ai.maxclicks.models;

/** A single rejected row from an import, surfaced as a preview of the failure log. */
public record ImportFailureSample(long rowNumber, String identifier, String reason) {}
