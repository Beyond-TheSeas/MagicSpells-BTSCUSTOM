/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 *  org.bukkit.event.inventory.InventoryType
 */
package com.nisovin.magicspells.util.managers;

import com.nisovin.magicspells.MagicSpells;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;

public class ExperienceBarManager {
    private final Map<Player, Object> locks = new HashMap<Player, Object>();

    public void update(Player player, int level, float percent) {
        this.update(player, level, percent, null);
    }

    public void update(Player player, int level, float percent, Object object) {
        Object lock = this.locks.get(player);
        if (lock == null || Objects.equals(object, lock)) {
            if (player.getOpenInventory().getType() == InventoryType.ENCHANTING) {
                return;
            }
            if (percent < 0.0f) {
                percent = 0.0f;
            }
            if (percent > 1.0f) {
                percent = 1.0f;
            }
            MagicSpells.getVolatileCodeHandler().setExperienceBar(player, level, percent);
        }
    }

    public void lock(Player player, Object object) {
        Object lock = this.locks.get(player);
        if (lock == null || lock.equals(object)) {
            this.locks.put(player, object);
        }
    }

    public void unlock(Player player, Object object) {
        Object lock = this.locks.get(player);
        if (lock == null) {
            return;
        }
        if (lock.equals(object)) {
            this.locks.remove(player);
        }
    }
}

