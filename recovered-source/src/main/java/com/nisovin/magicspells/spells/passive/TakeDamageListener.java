/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.entity.Projectile
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.entity.EntityDamageByEntityEvent
 *  org.bukkit.event.entity.EntityDamageEvent
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.spells.passive;

import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.OverridePriority;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItemData;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;

public class TakeDamageListener
extends PassiveListener {
    private final Set<MagicItemData> items = new HashSet<MagicItemData>();
    private final EnumSet<EntityDamageEvent.DamageCause> damageCauses = EnumSet.noneOf(EntityDamageEvent.DamageCause.class);

    @Override
    public void initialize(String var) {
        String[] split;
        if (var == null || var.isEmpty()) {
            return;
        }
        for (String s : split = var.split("\\|")) {
            s = s.trim();
            boolean isDamCause = false;
            for (EntityDamageEvent.DamageCause c : EntityDamageEvent.DamageCause.values()) {
                if (!s.equalsIgnoreCase(c.name())) continue;
                this.damageCauses.add(c);
                isDamCause = true;
                break;
            }
            if (isDamCause) continue;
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
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof LivingEntity)) {
            return;
        }
        LivingEntity entity = (LivingEntity)event.getEntity();
        LivingEntity attacker = this.getAttacker(event);
        if (!this.hasSpell(entity)) {
            return;
        }
        if (!this.canTrigger(entity)) {
            return;
        }
        if (this.items.isEmpty() && this.damageCauses.isEmpty()) {
            if (!this.isCancelStateOk(event.isCancelled())) {
                return;
            }
            boolean casted = this.passiveSpell.activate(entity, attacker);
            if (this.cancelDefaultAction(casted)) {
                event.setCancelled(true);
            }
            return;
        }
        if (this.damageCauses.isEmpty() || this.damageCauses.contains(event.getCause())) {
            if (!this.isCancelStateOk(event.isCancelled())) {
                return;
            }
            boolean casted = this.passiveSpell.activate(entity, attacker);
            if (this.cancelDefaultAction(casted)) {
                event.setCancelled(true);
            }
            return;
        }
        if (!(attacker instanceof Player)) {
            return;
        }
        ItemStack item = attacker.getEquipment().getItemInMainHand();
        if (item == null) {
            return;
        }
        if (BlockUtils.isAir(item)) {
            return;
        }
        MagicItemData itemData = MagicItems.getMagicItemDataFromItemStack(item);
        if (itemData == null) {
            return;
        }
        if (!this.items.isEmpty() && !this.contains(itemData)) {
            return;
        }
        if (!this.isCancelStateOk(event.isCancelled())) {
            return;
        }
        boolean casted = this.passiveSpell.activate(entity, attacker);
        if (this.cancelDefaultAction(casted)) {
            event.setCancelled(true);
        }
    }

    private LivingEntity getAttacker(EntityDamageEvent event) {
        if (!(event instanceof EntityDamageByEntityEvent)) {
            return null;
        }
        Entity e = ((EntityDamageByEntityEvent)event).getDamager();
        if (e instanceof LivingEntity) {
            return (LivingEntity)e;
        }
        if (e instanceof Projectile && ((Projectile)e).getShooter() instanceof LivingEntity) {
            return (LivingEntity)((Projectile)e).getShooter();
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

