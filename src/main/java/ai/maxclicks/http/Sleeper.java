package ai.maxclicks.http;

/** A pluggable sleep, so retry timing can be made deterministic in tests. */
@FunctionalInterface
public interface Sleeper {

    void sleep(long milliseconds) throws InterruptedException;
}
