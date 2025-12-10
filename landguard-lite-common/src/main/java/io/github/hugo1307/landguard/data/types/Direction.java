package io.github.hugo1307.landguard.data.types;

public enum Direction {
    NORTH,
    EAST,
    SOUTH,
    WEST,
    UP,
    DOWN;

    public static Direction fromString(String direction) {
        for (Direction value : values()) {
            if (value.name().equalsIgnoreCase(direction)) {
                return value;
            }
        }
        return null;
    }

}
