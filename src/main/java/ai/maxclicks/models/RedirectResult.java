package ai.maxclicks.models;

/** The outcome of a browser-redirect endpoint, with the resolved landing URL. */
public record RedirectResult(int status, String redirectUrl) {}
