package io.github.santiagosantofimio.grimoria.school;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public enum School {
    NONE("none", 0xFFFFFF, 1.0, 1.0, 1.0, 1.0, 0.0),
    FIRE("fire", 0xFF8A3D, 1.2, 0.9, 1.0, 1.0, 0.0),
    FROST("frost", 0x7FDBFF, 1.1, 0.9, 0.85, 1.0, 0.0),
    ARCANE("arcane", 0xC77DFF, 1.0, 0.85, 1.0, 1.2, 0.02);

    public static final class Modifiers {

        public static final Modifiers NEUTRAL = new Modifiers(1.0, 1.0, 1.0, 1.0, 0.0);

        private final double power;
        private final double cost;
        private final double cooldown;
        private final double range;
        private final double regenPerTick;

        public Modifiers(double power, double cost, double cooldown, double range, double regenPerTick) {
            this.power = power;
            this.cost = cost;
            this.cooldown = cooldown;
            this.range = range;
            this.regenPerTick = regenPerTick;
        }

        public double power() {
            return power;
        }

        public double cost() {
            return cost;
        }

        public double cooldown() {
            return cooldown;
        }

        public double range() {
            return range;
        }

        public double regenPerTick() {
            return regenPerTick;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Modifiers)) {
                return false;
            }
            Modifiers that = (Modifiers) other;
            return power == that.power && cost == that.cost && cooldown == that.cooldown && range == that.range && regenPerTick == that.regenPerTick;
        }

        @Override
        public int hashCode() {
            return Objects.hash(power, cost, cooldown, range, regenPerTick);
        }
    }

    public static final List<School> REAL = Arrays.asList(FIRE, FROST, ARCANE);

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
