package io.github.santiagosantofimio.grimoria.school;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SchoolTest {

    @Test
    void lookupByIdFindsEverySchool() {
        for (School school : School.REAL) {
            assertSame(school, School.byId(school.id()));
        }
    }

    @Test
    void unknownIdIsNone() {
        assertSame(School.NONE, School.byId("void"));
        assertSame(School.NONE, School.byId(""));
    }

    @Test
    void noneChangesNothing() {
        assertEquals(School.Modifiers.NEUTRAL, School.NONE.defaults());
    }

    @Test
    void defaultsStayModerate() {
        for (School school : School.REAL) {
            School.Modifiers modifiers = school.defaults();
            assertTrue(modifiers.power() >= 1.0 && modifiers.power() <= 1.25);
            assertTrue(modifiers.cost() >= 0.8 && modifiers.cost() <= 1.0);
            assertTrue(modifiers.cooldown() >= 0.8 && modifiers.cooldown() <= 1.0);
            assertTrue(modifiers.range() >= 1.0 && modifiers.range() <= 1.25);
            assertTrue(modifiers.regenPerTick() >= 0.0 && modifiers.regenPerTick() <= 0.03);
        }
    }
}
