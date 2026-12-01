/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.Item
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.spells.instant;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.util.InventoryUtil;
import com.nisovin.magicspells.util.MagicConfig;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;

public class MagnetSpell
extends InstantSpell
implements TargetedLocationSpell {
    private double radius = this.getConfigDouble("radius", 5.0);
    private final double velocity = this.getConfigDouble("velocity", 1.0);
    private final boolean teleport = this.getConfigBoolean("teleport-items", false);
    private final boolean forcePickup = this.getConfigBoolean("force-pickup", false);
    private final boolean removeItemGravity = this.getConfigBoolean("remove-item-gravity", false);

    public MagnetSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        if (this.radius > (double)MagicSpells.getGlobalRadius()) {
            this.radius = MagicSpells.getGlobalRadius();
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            List<Item> items = this.getNearbyItems(livingEntity.getLocation(), this.radius * (double)power);
            this.magnet(livingEntity.getLocation(), items, power);
        }
        this.playSpellEffects(EffectPosition.CASTER, (Entity)livingEntity);
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        List<Item> targetItems = this.getNearbyItems(target, this.radius * (double)power);
        this.magnet(target, targetItems, power);
        return true;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        return false;
    }

    private List<Item> getNearbyItems(Location center, double radius) {
        Collection entities = center.getWorld().getNearbyEntities(center, radius, radius, radius);
        ArrayList<Item> ret = new ArrayList<Item>();
        for (Entity e : entities) {
            Item i;
            ItemStack stack;
            if (!(e instanceof Item) || InventoryUtil.isNothing(stack = (i = (Item)e).getItemStack()) || i.isDead()) continue;
            if (this.forcePickup) {
                i.setPickupDelay(0);
                ret.add(i);
                continue;
            }
            if (i.getPickupDelay() >= i.getTicksLived()) continue;
            ret.add(i);
        }
        return ret;
    }

    private void magnet(Location location, Collection<Item> items, float power) {
        for (Item i : items) {
            this.magnet(location, i, power);
        }
    }

    private void magnet(Location origin, Item item, float power) {
        if (this.removeItemGravity) {
            item.setGravity(false);
        }
        if (this.teleport) {
            item.teleport(origin);
        } else {
            item.setVelocity(origin.toVector().subtract(item.getLocation().toVector()).normalize().multiply(this.velocity * (double)power));
        }
        this.playSpellEffects(EffectPosition.PROJECTILE, (Entity)item);
    }
}

