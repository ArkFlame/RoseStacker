package dev.rosewood.rosestacker.utils;

import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;

/**
 * Experience arithmetic for stacked entity kills. Pure (no Bukkit/NMS) so it can be unit tested.
 */
public final class StackExperience {

    private StackExperience() {
    }

    /**
     * @return the experience a whole stack drops: every killed entity gives its own experience
     */
    public static int forEntireStack(int perEntityExp, int stackSize) {
        return scale(perEntityExp, stackSize);
    }

    /**
     * @return the experience for a partial kill of {@code killedCount} entities out of a stack
     */
    public static int forPartialStack(int perEntityExp, int killedCount) {
        return scale(perEntityExp, killedCount);
    }

    /**
     * Runs a loot supplier. A loot table that throws (e.g. a server rejecting the loot context) yields empty loot,
     * so the entity's items are lost but its experience is still counted by the caller.
     */
    public static <T> List<T> lootOrEmpty(Supplier<? extends Collection<T>> loot) {
        try {
            Collection<T> result = loot.get();
            return result == null ? List.of() : List.copyOf(result);
        } catch (RuntimeException e) {
            return List.of();
        }
    }

    private static int scale(int perEntityExp, int count) {
        if (perEntityExp <= 0 || count <= 0)
            return 0;
        return (int) Math.min(Integer.MAX_VALUE, (long) perEntityExp * count);
    }
}
