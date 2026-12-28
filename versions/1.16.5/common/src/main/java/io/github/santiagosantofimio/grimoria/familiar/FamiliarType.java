package io.github.santiagosantofimio.grimoria.familiar;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public enum FamiliarType {
    WISP("wisp", 0x6FF2D8, settings(
            "damageLevel1", 2.0, "damageLevel2", 3.0, "damageLevel3", 4.0,
            "healthLevel1", 12.0, "healthLevel2", 16.0, "healthLevel3", 20.0,
            "attackSeconds", 1.5, "range", 10.0, "markSeconds", 10.0)),
    TOME("tome", 0xF0BE46, settings(
            "regenLevel1", 0.10, "regenLevel2", 0.15, "regenLevel3", 0.20,
            "healthLevel1", 10.0, "healthLevel2", 14.0, "healthLevel3", 18.0,
            "discountSeconds", 60.0, "discountMultiplier", 0.5)),
    GOLEM("golem", 0xBE6EFF, settings(
            "healthLevel1", 30.0, "healthLevel2", 40.0, "healthLevel3", 50.0,
            "damage", 3.0, "tauntRange", 8.0, "slowSeconds", 3.0,
            "sharedDamage", 0.2, "sharedDamageRange", 6.0));

    public static final List<FamiliarType> ALL = Collections.unmodifiableList(Arrays.asList(values()));

    private final String id;
    private final int color;
    private final Map<String, Double> settings;

    FamiliarType(String id, int color, Map<String, Double> settings) {
        this.id = id;
        this.color = color;
        this.settings = settings;
    }

    public String id() {
        return id;
    }

    public String entityId() {
        return "familiar_" + id;
    }

    public int color() {
        return color;
    }

    public Map<String, Double> settings() {
        return settings;
    }

    public static Optional<FamiliarType> byId(String id) {
        return ALL.stream().filter(type -> type.id.equals(id)).findFirst();
    }

    private static Map<String, Double> settings(Object... pairs) {
        Map<String, Double> values = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            values.put((String) pairs[i], (Double) pairs[i + 1]);
        }
        return values;
    }
}
