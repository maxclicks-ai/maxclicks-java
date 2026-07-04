package ai.maxclicks.http;

import java.nio.charset.StandardCharsets;

/** URL-encoding helpers for path segments and query components. */
public final class Uris {

    private static final boolean[] UNRESERVED = new boolean[128];

    static {
        for (char character = 'A'; character <= 'Z'; character++) UNRESERVED[character] = true;
        for (char character = 'a'; character <= 'z'; character++) UNRESERVED[character] = true;
        for (char character = '0'; character <= '9'; character++) UNRESERVED[character] = true;
        UNRESERVED['-'] = true;
        UNRESERVED['_'] = true;
        UNRESERVED['.'] = true;
        UNRESERVED['~'] = true;
    }

    private Uris() {}

    /**
     * Percent-encodes a single path segment. Every character outside the RFC 3986
     * unreserved set is encoded, so slashes and other separators cannot break out
     * of the segment.
     */
    public static String encodePathSegment(String value) {
        if (value == null) return "";
        StringBuilder builder = new StringBuilder(value.length());
        for (byte raw : value.getBytes(StandardCharsets.UTF_8)) {
            int character = raw & 0xFF;
            if (character < 128 && UNRESERVED[character]) {
                builder.append((char) character);
            } else {
                builder.append('%');
                builder.append(Character.toUpperCase(Character.forDigit((character >> 4) & 0xF, 16)));
                builder.append(Character.toUpperCase(Character.forDigit(character & 0xF, 16)));
            }
        }
        return builder.toString();
    }

    /** Encodes a query-string key or value (spaces become {@code %20}). */
    public static String encodeQueryComponent(String value) {
        return encodePathSegment(value);
    }
}
