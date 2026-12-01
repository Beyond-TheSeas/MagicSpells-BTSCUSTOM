/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.block.BlockBreakEvent
 */
package catt.snoop.magicspell112.spells;

import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.OverridePriority;
import com.nisovin.magicspells.util.Util;
import java.util.EnumSet;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;

public class BlockBreakListener
extends PassiveListener {
    private final EnumSet<Material> materials = EnumSet.noneOf(Material.class);

    @Override
    public void initialize(String var) {
        String[] split;
        if (var == null || var.isEmpty()) {
            return;
        }
        for (String s : split = var.split(",")) {
            Material m = Util.getMaterial(s = s.trim());
            if (m == null) continue;
            this.materials.add(m);
        }
    }

    @EventHandler
    @OverridePriority
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();
        if (!this.hasSpell((LivingEntity)player)) {
            return;
        }
        if (this.materials.isEmpty()) {
            if (!this.isCancelStateOk(event.isCancelled())) {
                return;
            }
            boolean casted = this.passiveSpell.activate((LivingEntity)player, block.getLocation().add(0.5, 0.5, 0.5));
            if (this.cancelDefaultAction(casted)) {
                event.setCancelled(true);
            }
            return;
        }
        if (!this.materials.contains(block.getType())) {
            return;
        }
        if (!this.isCancelStateOk(event.isCancelled())) {
            return;
        }
        boolean casted = this.passiveSpell.activate((LivingEntity)player, event.getBlock().getLocation().add(0.5, 0.5, 0.5));
        if (this.cancelDefaultAction(casted)) {
            event.setCancelled(true);
        }
    }
}

