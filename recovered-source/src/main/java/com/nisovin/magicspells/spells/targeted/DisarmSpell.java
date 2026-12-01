/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.Item
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.entity.EntityPickupItemEvent
 *  org.bukkit.inventory.EntityEquipment
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;

public class DisarmSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private Map<Item, UUID> disarmedItems;
    private Set<Material> disarmable;
    private final boolean dontDrop;
    private boolean preventTheft;
    private final int disarmDuration;
    private final String strInvalidItem;

    public DisarmSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        List<String> disarmableMaterials = this.getConfigStringList("disarmable-items", null);
        if (disarmableMaterials != null && !disarmableMaterials.isEmpty()) {
            this.disarmable = new HashSet<Material>();
            for (String itemName : disarmableMaterials) {
                ItemStack item;
                MagicItem magicItem = MagicItems.getMagicItemFromString(itemName);
                if (magicItem == null || (item = magicItem.getItemStack()) == null) continue;
                this.disarmable.add(item.getType());
            }
        }
        this.dontDrop = this.getConfigBoolean("dont-drop", false);
        this.preventTheft = this.getConfigBoolean("prevent-theft", true);
        this.disarmDuration = this.getConfigInt("disarm-duration", 100);
        this.strInvalidItem = this.getConfigString("str-invalid-item", "Your target could not be disarmed.");
        if (this.dontDrop) {
            this.preventTheft = false;
        }
        if (this.preventTheft) {
            this.disarmedItems = new HashMap<Item, UUID>();
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> target = this.getTargetedEntity(livingEntity, power);
            if (target == null) {
                return this.noTarget(livingEntity);
            }
            LivingEntity realTarget = target.getTarget();
            boolean disarmed = this.disarm(realTarget);
            if (!disarmed) {
                return this.noTarget(livingEntity, this.strInvalidItem);
            }
            this.playSpellEffects((Entity)livingEntity, (Entity)realTarget);
            this.sendMessages(livingEntity, realTarget, args2);
            return Spell.PostCastAction.NO_MESSAGES;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (!this.validTargetList.canTarget(caster, (Entity)target)) {
            return false;
        }
        boolean disarmed = this.disarm(target);
        if (disarmed) {
            this.playSpellEffects((Entity)caster, (Entity)target);
        }
        return disarmed;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        if (!this.validTargetList.canTarget((Entity)target)) {
            return false;
        }
        boolean disarmed = this.disarm(target);
        if (disarmed) {
            this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
        }
        return disarmed;
    }

    private boolean disarm(LivingEntity target) {
        ItemStack inHand = this.getItemInHand(target);
        if (this.disarmable != null && !this.disarmable.contains(inHand.getType())) {
            return false;
        }
        if (!this.dontDrop) {
            this.setItemInHand(target, null);
            Item item = target.getWorld().dropItemNaturally(target.getLocation(), inHand.clone());
            item.setPickupDelay(this.disarmDuration);
            if (this.preventTheft && target instanceof Player) {
                this.disarmedItems.put(item, target.getUniqueId());
            }
            return true;
        }
        this.setItemInHand(target, null);
        MagicSpells.scheduleDelayedTask(() -> {
            ItemStack inHand2 = this.getItemInHand(target);
            if (inHand2 == null || inHand2.getType() == Material.AIR) {
                this.setItemInHand(target, inHand);
            } else if (target instanceof Player) {
                int slot = ((Player)target).getInventory().firstEmpty();
                if (slot >= 0) {
                    ((Player)target).getInventory().setItem(slot, inHand);
                } else {
                    Item item = target.getWorld().dropItem(target.getLocation(), inHand);
                    item.setPickupDelay(0);
                }
            }
        }, this.disarmDuration);
        return true;
    }

    private ItemStack getItemInHand(LivingEntity entity) {
        EntityEquipment equip = entity.getEquipment();
        if (equip == null) {
            return null;
        }
        return equip.getItemInMainHand();
    }

    private void setItemInHand(LivingEntity entity, ItemStack item) {
        EntityEquipment equip = entity.getEquipment();
        if (equip == null) {
            return;
        }
        equip.setItemInMainHand(item);
    }

    @EventHandler(ignoreCancelled=true)
    public void onItemPickup(EntityPickupItemEvent event) {
        if (!this.preventTheft) {
            return;
        }
        Item item = event.getItem();
        if (!this.disarmedItems.containsKey(item)) {
            return;
        }
        if (this.disarmedItems.get(item).equals(event.getEntity().getUniqueId())) {
            this.disarmedItems.remove(item);
        } else {
            event.setCancelled(true);
        }
    }
}

