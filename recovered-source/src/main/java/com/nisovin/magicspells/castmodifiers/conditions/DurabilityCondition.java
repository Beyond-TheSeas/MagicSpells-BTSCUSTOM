/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.inventory.EntityEquipment
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.handlers.DebugHandler;
import java.util.HashSet;
import java.util.Set;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import party.folf.magicspells1_12.FDamageable;

public class DurabilityCondition
extends Condition {
    private Set<DurabilityChecker> durabilitySet;

    @Override
    public boolean initialize(String var) {
        this.durabilitySet = new HashSet<DurabilityChecker>();
        String[] args2 = var.split(",");
        for (int i = 0; i < args2.length; ++i) {
            DurabilityChecker durability = new DurabilityChecker();
            args2[i] = args2[i].toLowerCase();
            if (args2[i].startsWith("helmet")) {
                durability.slot = 0;
                if (!durability.determineOperatorAndValue(args2[i].substring(6))) {
                    continue;
                }
            } else if (args2[i].startsWith("helm")) {
                durability.slot = 0;
                if (!durability.determineOperatorAndValue(args2[i].substring(5))) {
                    continue;
                }
            } else if (args2[i].startsWith("chestplate")) {
                durability.slot = 1;
                if (!durability.determineOperatorAndValue(args2[i].substring(10))) {
                    continue;
                }
            } else if (args2[i].startsWith("leggings")) {
                durability.slot = 2;
                if (!durability.determineOperatorAndValue(args2[i].substring(8))) {
                    continue;
                }
            } else if (args2[i].startsWith("boots")) {
                durability.slot = 3;
                if (!durability.determineOperatorAndValue(args2[i].substring(5))) {
                    continue;
                }
            } else if (args2[i].startsWith("offhand")) {
                durability.slot = 4;
                if (!durability.determineOperatorAndValue(args2[i].substring(7))) {
                    continue;
                }
            } else if (args2[i].startsWith("hand")) {
                durability.slot = 5;
                if (!durability.determineOperatorAndValue(args2[i].substring(4))) {
                    continue;
                }
            } else if (args2[i].startsWith("mainhand")) {
                durability.slot = 5;
                if (!durability.determineOperatorAndValue(args2[i].substring(8))) continue;
            }
            this.durabilitySet.add(durability);
        }
        return true;
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.checkDurability(livingEntity);
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.checkDurability(target);
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }

    private boolean checkDurability(LivingEntity livingEntity) {
        EntityEquipment equipment = livingEntity.getEquipment();
        for (DurabilityChecker d : this.durabilitySet) {
            ItemStack item = null;
            switch (d.slot) {
                case 0: {
                    item = equipment.getHelmet();
                    break;
                }
                case 1: {
                    item = equipment.getChestplate();
                    break;
                }
                case 2: {
                    item = equipment.getLeggings();
                    break;
                }
                case 3: {
                    item = equipment.getBoots();
                    break;
                }
                case 4: {
                    item = equipment.getItemInOffHand();
                    break;
                }
                case 5: {
                    item = equipment.getItemInMainHand();
                }
            }
            if (item == null) {
                return false;
            }
            if (!FDamageable.isDamageable(item)) {
                return false;
            }
            short max = item.getType().getMaxDurability();
            if (max <= 0) continue;
            FDamageable meta = FDamageable.of(item);
            if (d.equals && max - meta.getDamage() != d.durability) {
                return false;
            }
            if (d.moreThan && max - meta.getDamage() <= d.durability) {
                return false;
            }
            if (!d.lessThan || max - meta.getDamage() < d.durability) continue;
            return false;
        }
        return true;
    }

    private static class DurabilityChecker {
        private int slot;
        private int durability;
        private boolean equals;
        private boolean moreThan;
        private boolean lessThan;

        private DurabilityChecker() {
        }

        private boolean determineOperatorAndValue(String str) {
            switch (str.charAt(0)) {
                case ':': 
                case '=': {
                    this.equals = true;
                    break;
                }
                case '<': {
                    this.lessThan = true;
                    break;
                }
                case '>': {
                    this.moreThan = true;
                    break;
                }
                default: {
                    return false;
                }
            }
            try {
                this.durability = Integer.parseInt(str.substring(1));
                return true;
            }
            catch (NumberFormatException e) {
                DebugHandler.debugNumberFormat(e);
                return false;
            }
        }
    }
}

