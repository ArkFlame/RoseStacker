package dev.rosewood.rosestacker.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Stack experience must scale by the number of killed entities: a stack of N entities that each give E
 * experience drops N x E. Loot failures must never remove the experience.
 */
class StackExperienceTest {

    @Test
    void entireStackScalesByStackSize() {
        assertEquals(35, StackExperience.forEntireStack(5, 7));
    }

    @Test
    void entireStackOfOneIsUnchanged() {
        assertEquals(5, StackExperience.forEntireStack(5, 1));
    }

    @Test
    void partialStackScalesByKilledCount() {
        assertEquals(12, StackExperience.forPartialStack(4, 3));
    }

    @Test
    void zeroExperienceStaysZero() {
        assertEquals(0, StackExperience.forEntireStack(0, 9));
        assertEquals(0, StackExperience.forPartialStack(0, 9));
    }

    @Test
    void entireStackScalingDoesNotOverflow() {
        assertEquals(Integer.MAX_VALUE, StackExperience.forEntireStack(Integer.MAX_VALUE, 2));
    }

    @Test
    void throwingLootTableYieldsEmptyLootAndExperienceStillScales() {
        List<Object> loot = assertDoesNotThrow(() -> StackExperience.lootOrEmpty(() -> {
            throw new IllegalStateException("loot table rejected context");
        }));
        assertTrue(loot.isEmpty());
        // A loot failure on each of 4 entities must still leave 4 x 6 experience
        assertEquals(24, StackExperience.forEntireStack(6, 4));
    }
}
