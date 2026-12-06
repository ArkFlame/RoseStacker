package dev.rosewood.rosestacker.utils;

import java.util.Collection;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Logger;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.loot.LootContext;
import org.bukkit.loot.LootTable;
import org.bukkit.loot.Lootable;

/**
 * Loot table population for stacked entities. Kept free of plugin/server singletons so it can be unit tested.
 */
public final class EntityLoot {

    private static final Logger LOGGER = Logger.getLogger("RoseStacker");
    private static final AtomicBoolean WARNED = new AtomicBoolean();

    private EntityLoot() {
    }

    /**
     * @return the loot the entity's loot table produces for the given context, or an empty collection if the entity
     *         has no loot table
     */
    public static Collection<ItemStack> populate(LivingEntity entity, Player killer, Location lootedLocation, Integer lootingModifier, Random random) {
        if (entity instanceof Lootable lootable) {
            LootTable table = lootable.getLootTable();
            if (table == null)
                return Set.of();

            LootContext.Builder builder = new LootContext.Builder(lootedLocation)
                    .lootedEntity(entity)
                    .killer(killer);
            if (lootingModifier != null)
                builder.lootingModifier(lootingModifier);

            try {
                return table.populateLoot(random, builder.build());
            } catch (IllegalArgumentException e) {
                // Leaf 26.x rejects loot contexts that lack a parameter the Bukkit LootContext cannot express
                // (e.g. damage_source). Losing this entity's loot must not abort the stack's drops (items and XP).
                if (WARNED.compareAndSet(false, true))
                    LOGGER.warning("Could not generate loot for " + entity.getType() + ": " + e.getMessage()
                            + " (further occurrences are suppressed)");
                return Set.of();
            }
        }

        return Set.of();
    }
}
