package ai.maxclicks.models;

import java.util.List;

/** Factory for a data path: a path into a data payload, as property-key segments. */
public final class DataPath {

    private DataPath() {}

    /** Builds a data path from its property-key segments. */
    public static List<String> of(String... segments) {
        return List.of(segments);
    }
}
