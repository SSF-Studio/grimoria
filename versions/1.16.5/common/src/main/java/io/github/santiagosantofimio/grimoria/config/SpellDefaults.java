package io.github.santiagosantofimio.grimoria.config;

import io.github.santiagosantofimio.grimoria.school.School;
import io.github.santiagosantofimio.grimoria.spell.SpellStats;

import java.util.Arrays;
import java.util.List;

public final class SpellDefaults {

    public static final class Entry {

        private final String id;
        private final SpellStats stats;
        private final int color;
        private final School school;

        public Entry(String id, SpellStats stats, int color, School school) {
            this.id = id;
            this.stats = stats;
            this.color = color;
            this.school = school;
        }

        public String id() {
            return id;
        }

        public SpellStats stats() {
            return stats;
        }

        public int color() {
            return color;
        }

        public School school() {
            return school;
        }
    }

    public static final Entry FIRE_DART = new Entry("fire_dart", new SpellStats(12.0, 20, 6.0, 24.0), 0xFF8A3D, School.FIRE);
    public static final Entry FROST_NOVA = new Entry("frost_nova", new SpellStats(25.0, 100, 1.0, 5.0), 0x7FDBFF, School.FROST);
    public static final Entry ARCANE_LEAP = new Entry("arcane_leap", new SpellStats(18.0, 40, 1.0, 8.0), 0xC77DFF, School.ARCANE);
    public static final Entry REMEDY = new Entry("remedy", new SpellStats(20.0, 60, 8.0, 0.0), 0x7CE38B, School.ARCANE);
    public static final Entry GUST = new Entry("gust", new SpellStats(15.0, 30, 1.0, 8.0), 0xD6E6F2, School.ARCANE);
    public static final Entry AEGIS = new Entry("aegis", new SpellStats(30.0, 200, 1.0, 0.0), 0xFFD257, School.ARCANE);
    public static final Entry CHAIN_LIGHTNING = new Entry("chain_lightning", new SpellStats(28.0, 60, 6.0, 20.0), 0x9AD1FF, School.ARCANE);
    public static final Entry LIFE_DRAIN = new Entry("life_drain", new SpellStats(22.0, 50, 5.0, 16.0), 0xE0507A, School.ARCANE);
    public static final Entry ROOTS = new Entry("roots", new SpellStats(24.0, 160, 1.0, 6.0), 0x8FBF4D, School.ARCANE);
    public static final Entry FEATHER = new Entry("feather", new SpellStats(16.0, 120, 1.0, 0.0), 0xFFF0C2, School.ARCANE);
    public static final Entry MAGNET = new Entry("magnet", new SpellStats(8.0, 40, 1.0, 12.0), 0xFF6B6B, School.ARCANE);
    public static final Entry FAMILIAR = new Entry("familiar", new SpellStats(45.0, 600, 1.0, 0.0), 0x6FF2D8, School.ARCANE);
    public static final Entry EMBER_BURST = new Entry("ember_burst", new SpellStats(22.0, 60, 5.0, 18.0), 0xFF5A1F, School.FIRE);
    public static final Entry ICE_LANCE = new Entry("ice_lance", new SpellStats(20.0, 40, 7.0, 26.0), 0xB8F0FF, School.FROST);
    public static final Entry ARCANE_PULSE = new Entry("arcane_pulse", new SpellStats(18.0, 50, 4.0, 7.0), 0xA06BFF, School.ARCANE);
    public static final Entry HEX_MARK = new Entry("hex_mark", new SpellStats(14.0, 80, 1.0, 22.0), 0xE6A8FF, School.ARCANE);

    public static final List<Entry> ALL = Arrays.asList(FIRE_DART, FROST_NOVA, ARCANE_LEAP, REMEDY, GUST, AEGIS,
            CHAIN_LIGHTNING, LIFE_DRAIN, ROOTS, FEATHER, MAGNET, FAMILIAR,
            EMBER_BURST, ICE_LANCE, ARCANE_PULSE, HEX_MARK);

    private SpellDefaults() {
    }
}
