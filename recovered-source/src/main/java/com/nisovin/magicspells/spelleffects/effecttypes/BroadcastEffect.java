/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.spelleffects.effecttypes;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.spelleffects.SpellEffect;
import com.nisovin.magicspells.util.Util;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class BroadcastEffect
extends SpellEffect {
    private String message;
    private int range;
    private int rangeSq;
    private boolean targeted;

    @Override
    public void loadFromConfig(ConfigurationSection config) {
        this.message = config.getString("message", "");
        this.range = config.getInt("range", 0);
        this.rangeSq = this.range * this.range;
        this.targeted = config.getBoolean("targeted", false);
    }

    @Override
    public Runnable playEffectLocation(Location location) {
        this.broadcast(location, this.message);
        return null;
    }

    @Override
    public Runnable playEffectEntity(Entity entity) {
        if (this.targeted) {
            if (entity instanceof Player) {
                MagicSpells.sendMessage(this.message, (LivingEntity)((Player)entity), null);
            }
            return null;
        }
        String msg = this.message;
        if (entity instanceof Player) {
            msg = msg.replace("%a", ((Player)entity).getDisplayName()).replace("%t", ((Player)entity).getDisplayName()).replace("%n", entity.getName());
        }
        this.broadcast(entity == null ? null : entity.getLocation(), msg);
        return null;
    }

    private void broadcast(Location location, String message) {
        if (this.range <= 0) {
            Util.forEachPlayerOnline(player -> MagicSpells.sendMessage(message, (LivingEntity)player, null));
            return;
        }
        if (location == null) {
            return;
        }
        for (Player player2 : Bukkit.getOnlinePlayers()) {
            if (!player2.getWorld().equals(location.getWorld()) || player2.getLocation().distanceSquared(location) > (double)this.rangeSq) continue;
            MagicSpells.sendMessage(message, (LivingEntity)player2, null);
        }
    }
}

