/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Arrow
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.entity.EntityDamageByEntityEvent
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.spells.passive;

import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.OverridePriority;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItemData;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import java.util.HashSet;
import java.util.Set;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;

public class HitArrowListener
extends PassiveListener {
    private final Set<MagicItemData> items = new HashSet<MagicItemData>();

    @Override
    public void initialize(String var) {
        String[] split;
        if (var == null || var.isEmpty()) {
            return;
        }
        for (String s : split = var.split("\\|")) {
            s = s.trim();
            MagicItem magicItem = MagicItems.getMagicItemFromString(s);
            MagicItemData itemData = null;
            if (magicItem != null) {
                itemData = magicItem.getMagicItemData();
            }
            if (itemData == null) continue;
            this.items.add(itemData);
        }
    }

    @EventHandler
    @OverridePriority
    public void onDamage(EntityDamageByEntityEvent event) {
        LivingEntity attacker = this.getAttacker(event);
        if (attacker == null || !(event.getEntity() instanceof LivingEntity)) {
            return;
        }
        LivingEntity attacked = (LivingEntity)event.getEntity();
        if (!this.hasSpell(attacker)) {
            return;
        }
        if (!this.canTrigger(attacker)) {
            return;
        }
        if (this.items.isEmpty()) {
            if (!this.isCancelStateOk(event.isCancelled())) {
                return;
            }
            boolean casted = this.passiveSpell.activate(attacker, attacked);
            if (this.cancelDefaultAction(casted)) {
                event.setCancelled(true);
            }
            return;
        }
        ItemStack item = attacker.getEquipment().getItemInMainHand();
        if (item == null) {
            return;
        }
        if (BlockUtils.isAir(item.getType())) {
            return;
        }
        MagicItemData data = MagicItems.getMagicItemDataFromItemStack(item);
        if (!this.contains(data)) {
            return;
        }
        if (!this.isCancelStateOk(event.isCancelled())) {
            return;
        }
        boolean casted = this.passiveSpell.activate(attacker, attacked);
        if (this.cancelDefaultAction(casted)) {
            event.setCancelled(true);
        }
    }

    private LivingEntity getAttacker(EntityDamageByEntityEvent event) {
        Entity e = event.getDamager();
        if (!(e instanceof Arrow)) {
            return null;
        }
        if (((Arrow)e).getShooter() != null && ((Arrow)e).getShooter() instanceof LivingEntity) {
            return (LivingEntity)((Arrow)e).getShooter();
        }
        return null;
    }

    private boolean contains(MagicItemData itemData) {
        for (MagicItemData data : this.items) {
            if (!data.equals(itemData)) continue;
            return true;
        }
        return false;
    }
}

