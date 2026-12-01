/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.Event$Result
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.block.Action
 *  org.bukkit.event.player.PlayerInteractEvent
 */
package com.nisovin.magicspells.spells.passive;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.OverridePriority;
import com.nisovin.magicspells.util.Util;
import java.util.EnumSet;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

public class RightClickBlockTypeListener
extends PassiveListener {
    private final EnumSet<Material> materials = EnumSet.noneOf(Material.class);

    @Override
    public void initialize(String var) {
        String[] split;
        for (String s : split = var.split(",")) {
            Material m = Util.getMaterial(s = s.trim());
            if (m == null) {
                MagicSpells.error("Invalid type on rightClickBlockType trigger '" + var + "' on passive spell '" + this.passiveSpell.getInternalName() + "'");
                continue;
            }
            this.materials.add(m);
        }
    }

    @EventHandler
    @OverridePriority
    public void onRightClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        if (!this.materials.isEmpty() && !this.materials.contains(event.getClickedBlock().getType())) {
            return;
        }
        if (!this.hasSpell((LivingEntity)event.getPlayer())) {
            return;
        }
        if (!this.isCancelStateOk(this.isCancelled(event))) {
            return;
        }
        boolean casted = this.passiveSpell.activate((LivingEntity)event.getPlayer(), event.getClickedBlock().getLocation().add(0.5, 0.5, 0.5));
        if (!this.cancelDefaultAction(casted)) {
            return;
        }
        event.setCancelled(true);
    }

    private boolean isCancelled(PlayerInteractEvent event) {
        return event.useInteractedBlock() == Event.Result.DENY;
    }
}

