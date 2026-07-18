package ai.maxclicks.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** A display color for tags and communication topics. */
public enum BadgeColor {
    RED("red"),
    ORANGE("orange"),
    AMBER("amber"),
    YELLOW("yellow"),
    LIME("lime"),
    GREEN("green"),
    EMERALD("emerald"),
    TEAL("teal"),
    CYAN("cyan"),
    SKY("sky"),
    BLUE("blue"),
    INDIGO("indigo"),
    VIOLET("violet"),
    PURPLE("purple"),
    FUCHSIA("fuchsia"),
    PINK("pink"),
    ROSE("rose"),
    ZINC("zinc");

    private final String wire;

    BadgeColor(String wire) {
        this.wire = wire;
    }

    @JsonValue
    public String wire() {
        return wire;
    }

    @JsonCreator
    public static BadgeColor fromWire(String value) {
        for (BadgeColor color : values()) {
            if (color.wire.equals(value)) return color;
        }
        throw new IllegalArgumentException("Unknown badge color: " + value);
    }
}
