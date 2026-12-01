/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.Item
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.ValidTargetChecker;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class CaptureSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private String itemName = this.getConfigString("item-name", null);
    private final List<String> itemLore = this.getConfigStringList("item-lore", null);
    private final boolean gravity = this.getConfigBoolean("gravity", true);
    private final boolean addToInventory = this.getConfigBoolean("add-to-inventory", false);
    private final boolean powerAffectsQuantity = this.getConfigBoolean("power-affects-quantity", true);

    public CaptureSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        if (this.itemName != null) {
            this.itemName = Util.colorize(this.itemName);
        }
        if (this.itemLore != null) {
            for (int i = 0; i < this.itemLore.size(); ++i) {
                this.itemLore.set(i, Util.colorize(this.itemLore.get(i)));
            }
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> target = this.getTargetedEntity(livingEntity, power, this.getValidTargetChecker());
            if (target == null) {
                return this.noTarget(livingEntity);
            }
            boolean ok = this.capture(livingEntity, target.getTarget(), target.getPower());
            if (!ok) {
                return this.noTarget(livingEntity);
            }
            this.sendMessages(livingEntity, target.getTarget(), args2);
            return Spell.PostCastAction.NO_MESSAGES;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (!target.getType().isSpawnable()) {
            return false;
        }
        if (!this.validTargetList.canTarget(caster, (Entity)target)) {
            return false;
        }
        return this.capture(caster, target, power);
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        if (!target.getType().isSpawnable()) {
            return false;
        }
        if (!this.validTargetList.canTarget((Entity)target)) {
            return false;
        }
        return this.capture(null, target, power);
    }

    @Override
    public ValidTargetChecker getValidTargetChecker() {
        return entity -> !(entity instanceof Player) && entity.getType().isSpawnable();
    }

    private boolean capture(LivingEntity caster, LivingEntity target, float power) {
        int q;
        ItemStack item = Util.getEggItemForEntityType(target.getType());
        if (item == null) {
            return false;
        }
        if (this.powerAffectsQuantity && (q = Math.round(power)) > 1) {
            item.setAmount(q);
        }
        String entityName = MagicSpells.getEntityNames().get(target.getType());
        if (this.itemName != null || this.itemLore != null) {
            if (entityName == null) {
                entityName = "unknown";
            }
            ItemMeta meta = item.getItemMeta();
            if (this.itemName != null) {
                meta.setDisplayName(this.itemName.replace("%name%", entityName));
            }
            if (this.itemLore != null) {
                ArrayList<String> lore = new ArrayList<String>();
                for (String l : this.itemLore) {
                    lore.add(l.replace("%name%", entityName));
                }
                meta.setLore(lore);
            }
            item.setItemMeta(meta);
        }
        target.remove();
        boolean added = false;
        if (this.addToInventory && caster != null && caster instanceof Player) {
            added = Util.addToInventory((Inventory)((Player)caster).getInventory(), item, false, false);
        }
        if (!added) {
            Item dropped = target.getWorld().dropItem(target.getLocation().add(0.0, 1.0, 0.0), item);
            dropped.setItemStack(item);
            dropped.setGravity(this.gravity);
        }
        if (caster != null) {
            this.playSpellEffects((Entity)caster, target.getLocation());
        } else {
            this.playSpellEffects(EffectPosition.TARGET, target.getLocation());
        }
        return true;
    }
}

