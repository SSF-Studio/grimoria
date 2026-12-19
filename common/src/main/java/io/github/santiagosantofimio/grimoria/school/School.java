package io.github.santiagosantofimio.grimoria.school;

import java.util.List;

public enum School {
    NONE("none", 0xFFFFFF, 1.0, 1.0, 1.0, 1.0, 0.0),
    FIRE("fire", 0xFF8A3D, 1.2, 0.9, 1.0, 1.0, 0.0),
    FROST("frost", 0x7FDBFF, 1.1, 0.9, 0.85, 1.0, 0.0),
    ARCANE("arcane", 0xC77DFF, 1.0, 0.85, 1.0, 1.2, 0.02);

    public record Modifiers(double power, double cost, double cooldown, double range, double regenPerTick) {

        public static final Modifiers NEUTRAL = new Modifiers(1.0, 1.0, 1.0, 1.0, 0.0);
    }

    public static final List<School> REAL = List.of(FIRE, FROST, ARCANE);

    private final String id;
    private final int color;
    private final Modifiers defaults;

    School(String id, int color, double power, double cost, double cooldown, double range, double regenPerTick) {
        this.id = id;
        this.color = color;
        this.defaults = new Modifiers(power, cost, cooldown, range, regenPerTick);
    }

    public String id() {
        return id;
    }

    public int color() {
        return color;
    }

    public Modifiers defaults() {
        return defaults;
    }

    public static School byId(String id) {
        for (School school : REAL) {
            if (school.id.equals(id)) {
                return school;
            }
        }
        return NONE;
    }
}
