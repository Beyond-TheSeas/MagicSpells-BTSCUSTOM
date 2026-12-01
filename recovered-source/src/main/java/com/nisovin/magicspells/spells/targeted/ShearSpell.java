/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.DyeColor
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Sheep
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.material.Wool
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import java.util.Random;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Sheep;
import org.bukkit.inventory.ItemStack;
import org.bukkit.material.Wool;

public class ShearSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private final Random random = new Random();
    private DyeColor dye;
    private String requestedColor = this.getConfigString("wool-color", "");
    private final int minWool = this.getConfigInt("min-wool-drop", 1);
    private final int maxWool = this.getConfigInt("max-wool-drop", 3);
    private final double dropOffset = this.getConfigDouble("drop-offset", 1.0);
    private final boolean forceWoolColor = this.getConfigBoolean("force-wool-color", false);
    private final boolean randomWoolColor = this.getConfigBoolean("random-wool-color", false);
    private boolean configuredCorrectly;

    public ShearSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public void initialize() {
        super.initialize();
        this.configuredCorrectly = this.parseSpell();
        if (!this.configuredCorrectly) {
            MagicSpells.error("ShearSpell " + this.internalName + " was configured incorrectly!");
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> target = this.getTargetedEntity(livingEntity, power);
            if (target == null) {
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            if (!(target.getTarget() instanceof Sheep)) {
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            boolean done = this.shear((Sheep)target.getTarget());
            if (!done) {
                return this.noTarget(livingEntity);
            }
            this.sendMessages(livingEntity, target.getTarget(), args2);
            return Spell.PostCastAction.NO_MESSAGES;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (!(target instanceof Sheep)) {
            return false;
        }
        return this.shear((Sheep)target);
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        if (!(target instanceof Sheep)) {
            return false;
        }
        return this.shear((Sheep)target);
    }

    private boolean parseSpell() {
        if (this.forceWoolColor && this.requestedColor != null) {
            try {
                this.dye = DyeColor.valueOf((String)this.requestedColor);
            }
            catch (IllegalArgumentException e) {
                MagicSpells.error("Invalid wool color defined. Will use sheep's color instead.");
                this.requestedColor = null;
                return false;
            }
        }
        return true;
    }

    private DyeColor randomizeDyeColor() {
        DyeColor[] allDyes = DyeColor.values();
        int dyePosition = this.random.nextInt(allDyes.length);
        return allDyes[dyePosition];
    }

    private boolean shear(Sheep sheep) {
        if (!this.configuredCorrectly) {
            return false;
        }
        if (sheep.isSheared()) {
            return false;
        }
        if (!sheep.isAdult()) {
            return false;
        }
        DyeColor color = sheep.getColor();
        Location location = sheep.getLocation();
        Wool wool = this.forceWoolColor && !this.randomWoolColor && this.dye != null ? new Wool(this.dye) : (this.forceWoolColor && this.randomWoolColor ? new Wool(this.randomizeDyeColor()) : new Wool(color));
        ItemStack woolBlock = wool.toItemStack(1);
        int count = this.maxWool != 0 ? this.random.nextInt(this.maxWool - this.minWool + 1) + this.minWool : this.random.nextInt(this.minWool + 1);
        sheep.setSheared(true);
        location.add(0.0, this.dropOffset, 0.0);
        for (int i = 0; i < count; ++i) {
            sheep.getWorld().dropItemNaturally(location, woolBlock);
        }
        return true;
    }
}

