/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.Event$Result
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.block.Action
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.inventory.EquipmentSlot
 */
package com.nisovin.magicspells.spells.passive;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.MagicLocation;
import com.nisovin.magicspells.util.OverridePriority;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;

public class RightClickBlockCoordListener
extends PassiveListener {
    private MagicLocation magicLocation;

    @Override
    public void initialize(String var) {
        String[] split;
        for (String s : split = var.split(";")) {
            try {
                String[] data = s.split(",");
                String world = data[0];
                int x = Integer.parseInt(data[1]);
                int y = Integer.parseInt(data[2]);
                int z = Integer.parseInt(data[3]);
                this.magicLocation = new MagicLocation(world, x, y, z);
            }
            catch (NumberFormatException e) {
                MagicSpells.error("Invalid coords on rightClickBlockCoord trigger for spell '" + this.passiveSpell.getInternalName() + "'");
            }
        }
    }

    @EventHandler
    @OverridePriority
    public void onRightClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Location location = event.getClickedBlock().getLocation();
        MagicLocation loc = new MagicLocation(location.getWorld().getName(), location.getBlockX(), location.getBlockY(), location.getBlockZ());
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        if (!this.magicLocation.equals(loc)) {
            return;
        }
        if (!this.isCancelStateOk(this.isCancelled(event))) {
            return;
        }
        if (!this.hasSpell((LivingEntity)event.getPlayer())) {
            return;
        }
        boolean casted = this.passiveSpell.activate((LivingEntity)event.getPlayer(), location.add(0.5, 0.5, 0.5));
        if (this.cancelDefaultAction(casted)) {
            event.setCancelled(true);
        }
    }

    private boolean isCancelled(PlayerInteractEvent event) {
        return event.useInteractedBlock() == Event.Result.DENY;
    }
}

