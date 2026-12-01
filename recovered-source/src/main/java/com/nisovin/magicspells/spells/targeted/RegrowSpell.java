/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.DyeColor
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Sheep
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
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Sheep;

public class RegrowSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private DyeColor dye;
    private final Random random;
    private final String requestedColor = this.getConfigString("wool-color", "");
    private final boolean forceWoolColor = this.getConfigBoolean("force-wool-color", false);
    private final boolean randomWoolColor = this.getConfigBoolean("random-wool-color", false);
    private boolean configuredCorrectly;

    public RegrowSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.random = new Random();
    }

    @Override
    public void initialize() {
        super.initialize();
        this.configuredCorrectly = this.parseSpell();
        if (!this.configuredCorrectly) {
            MagicSpells.error("RegrowSpell " + this.internalName + " was configured incorrectly!");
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
            boolean done = this.grow((Sheep)target.getTarget());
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
        return this.grow((Sheep)target);
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        if (!(target instanceof Sheep)) {
            return false;
        }
        return this.grow((Sheep)target);
    }

    private boolean grow(Sheep sheep) {
        if (!this.configuredCorrectly) {
            return false;
        }
        if (!sheep.isSheared()) {
            return false;
        }
        if (!sheep.isAdult()) {
            return false;
        }
        if (this.forceWoolColor && this.randomWoolColor) {
            sheep.setColor(this.randomizeDyeColor());
        } else if (this.forceWoolColor && this.dye != null) {
            sheep.setColor(this.dye);
        }
        sheep.setSheared(false);
        return true;
    }

    private DyeColor randomizeDyeColor() {
        DyeColor[] allDyes = DyeColor.values();
        int dyePosition = this.random.nextInt(allDyes.length);
        return allDyes[dyePosition];
    }

    private boolean parseSpell() {
        if (this.forceWoolColor && !this.requestedColor.isEmpty()) {
            try {
                this.dye = DyeColor.valueOf((String)this.requestedColor);
            }
            catch (IllegalArgumentException e) {
                MagicSpells.error("Invalid wool color defined. Will use sheep's color instead.");
                return false;
            }
        }
        return true;
    }
}

