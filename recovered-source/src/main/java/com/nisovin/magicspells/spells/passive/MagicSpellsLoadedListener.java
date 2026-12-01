/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.World
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.EventHandler
 */
package com.nisovin.magicspells.spells.passive;

import com.nisovin.magicspells.events.MagicSpellsLoadedEvent;
import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.OverridePriority;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;

public class MagicSpellsLoadedListener
extends PassiveListener {
    @Override
    public void initialize(String var) {
    }

    @EventHandler
    @OverridePriority
    public void onLoaded(MagicSpellsLoadedEvent e) {
        for (World world : Bukkit.getWorlds()) {
            for (LivingEntity livingEntity : world.getLivingEntities()) {
                if (!this.canTrigger(livingEntity) || !this.hasSpell(livingEntity)) continue;
                this.passiveSpell.activate(livingEntity);
            }
        }
    }
}

