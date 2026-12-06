package dev.rosewood.rosestacker.utils;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.util.Collection;
import java.util.Random;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.bukkit.loot.LootTable;
import org.bukkit.loot.Lootable;
import org.junit.jupiter.api.Test;

/**
 * Reproduces "IllegalArgumentException: Missing required parameters" from Leaf 26.3: the server's loot table
 * rejects the context built from the Bukkit LootContext.Builder. The exception must not escape getEntityLoot,
 * otherwise calculateEntityDrops aborts and the stack's experience is never dropped.
 */
class EntityUtilsLootTest {

    private static final String SERVER_ERROR = "Missing required parameters: [minecraft:damage_source]";

    @Test
    void lootTableRejectingContextDoesNotAbortEntityLoot() {
        LootTable table = (LootTable) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{LootTable.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("populateLoot"))
                        throw new IllegalArgumentException(SERVER_ERROR);
                    return defaultValue(method.getReturnType());
                });
        LivingEntity entity = (LivingEntity) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{LivingEntity.class, Lootable.class}, (proxy, method, args) -> {
                    if (method.getName().equals("getLootTable"))
                        return table;
                    return defaultValue(method.getReturnType());
                });

        Collection<?> loot = assertDoesNotThrow(() ->
                EntityLoot.populate(entity, null, new Location(world(), 0, 0, 0), null, new Random()));
        assertTrue(loot.isEmpty());
    }

    private static World world() {
        return (World) Proxy.newProxyInstance(EntityUtilsLootTest.class.getClassLoader(), new Class<?>[]{World.class},
                (proxy, method, args) -> defaultValue(method.getReturnType()));
    }

    private static Object defaultValue(Class<?> type) {
        if (type == boolean.class) return false;
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        if (type == float.class) return 0f;
        if (type == double.class) return 0d;
        return null;
    }
}
