/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.entity.Arrow
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Projectile
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.entity.EntityDamageByEntityEvent
 *  org.bukkit.event.entity.ProjectileHitEvent
 *  org.bukkit.event.entity.ProjectileLaunchEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.metadata.FixedMetadataValue
 *  org.bukkit.metadata.MetadataValue
 *  org.bukkit.plugin.Plugin
 */
package com.nisovin.magicspells.spells.passive;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.OverridePriority;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItemData;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Material;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.plugin.Plugin;

public class MissArrowListener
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
    public void onHitEntity(EntityDamageByEntityEvent event) {
        LivingEntity attacker = this.getAttacker(event);
        if (attacker == null) {
            return;
        }
        String name = attacker.getName();
        UUID id = attacker.getUniqueId();
        if (event.getDamager() instanceof Arrow && event.getDamager().hasMetadata("mal-" + id + '-' + name) && !event.getEntity().getMetadata("mal-" + id + '-' + name).isEmpty()) {
            ((ArrowParticle)((MetadataValue)event.getDamager().getMetadata("mal-" + id + '-' + name).get(0)).value()).setHitEntity(true);
        }
    }

    @EventHandler
    @OverridePriority
    public void onDamage(ProjectileHitEvent event) {
        LivingEntity attacker = this.getAttacker(event);
        if (attacker == null) {
            return;
        }
        if (!(event.getEntity() instanceof Arrow)) {
            return;
        }
        String name = attacker.getName();
        UUID id = attacker.getUniqueId();
        if (!event.getEntity().hasMetadata("mal-" + id + '-' + name)) {
            return;
        }
        if (event.getEntity().getMetadata("mal-" + id + '-' + name).isEmpty()) {
            return;
        }
        ArrowParticle arrowParticle = (ArrowParticle)((MetadataValue)event.getEntity().getMetadata("mal-" + id + '-' + name).get(0)).value();
        if (arrowParticle.isHitEntity()) {
            return;
        }
        if (!this.hasSpell(attacker)) {
            return;
        }
        if (!this.canTrigger(attacker)) {
            return;
        }
        if (this.items.isEmpty()) {
            this.passiveSpell.activate(attacker, event.getEntity().getLocation());
            return;
        }
        ItemStack item = attacker.getEquipment().getItemInMainHand();
        if (item == null) {
            return;
        }
        if (item.getType().equals((Object)Material.AIR)) {
            return;
        }
        MagicItemData itemData = MagicItems.getMagicItemDataFromItemStack(item);
        if (!this.contains(itemData)) {
            return;
        }
        this.passiveSpell.activate(attacker, event.getEntity().getLocation());
    }

    private boolean contains(MagicItemData itemData) {
        for (MagicItemData data : this.items) {
            if (!data.equals(itemData)) continue;
            return true;
        }
        return false;
    }

    private LivingEntity getAttacker(ProjectileHitEvent event) {
        Projectile e = event.getEntity();
        if (!(e instanceof Arrow)) {
            return null;
        }
        if (e.getShooter() != null && e.getShooter() instanceof LivingEntity) {
            return (LivingEntity)e.getShooter();
        }
        return null;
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

    @EventHandler
    public void shoot(ProjectileLaunchEvent event) {
        if (event.getEntity() != null && event.getEntity().getShooter() != null && event.getEntity().getShooter() instanceof LivingEntity && event.getEntity() instanceof Arrow) {
            LivingEntity p = (LivingEntity)event.getEntity().getShooter();
            ArrowParticle arrowParticle = new ArrowParticle(p);
            event.getEntity().setMetadata("mal-" + p.getUniqueId() + '-' + p.getName(), (MetadataValue)new FixedMetadataValue((Plugin)MagicSpells.getInstance(), (Object)arrowParticle));
        }
    }

    private static class ArrowParticle {
        private final LivingEntity origCaster;
        private boolean hitEntity;

        private ArrowParticle(LivingEntity origCaster) {
            this.origCaster = origCaster;
        }

        public LivingEntity getOrigCaster() {
            return this.origCaster;
        }

        public boolean isHitEntity() {
            return this.hitEntity;
        }

        public void setHitEntity(boolean hitEntity) {
            this.hitEntity = hitEntity;
        }
    }
}

