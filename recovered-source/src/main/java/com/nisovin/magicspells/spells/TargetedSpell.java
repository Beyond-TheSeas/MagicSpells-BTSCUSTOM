/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Effect
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.spells;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.ValidTargetChecker;
import java.util.regex.Pattern;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public abstract class TargetedSpell
extends InstantSpell {
    private static final Pattern chatVarCasterMatchPattern = Pattern.compile("%castervar:[A-Za-z0-9_]+(:[0-9]+)?%", 10);
    private static final Pattern chatVarTargetMatchPattern = Pattern.compile("%targetvar:[A-Za-z0-9_]+(:[0-9]+)?%", 10);
    protected boolean targetSelf = this.getConfigBoolean("target-self", false);
    protected boolean alwaysActivate = this.getConfigBoolean("always-activate", false);
    protected boolean playFizzleSound = this.getConfigBoolean("play-fizzle-sound", false);
    protected String spellNameOnFail = this.getConfigString("spell-on-fail", "");
    protected Subspell spellOnFail;
    protected String strNoTarget = this.getConfigString("str-no-target", "");
    protected String strCastTarget = this.getConfigString("str-cast-target", "");

    public TargetedSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public void initialize() {
        super.initialize();
        if (this.spellNameOnFail.isEmpty()) {
            return;
        }
        this.spellOnFail = new Subspell(this.spellNameOnFail);
        if (!this.spellOnFail.process()) {
            this.spellOnFail = null;
            MagicSpells.error("Spell '" + this.internalName + "' has an invalid spell-on-fail defined!");
        }
    }

    protected void sendMessages(LivingEntity caster, LivingEntity target, String[] args2) {
        if (!(caster instanceof Player)) {
            return;
        }
        String targetName = this.getTargetName(target);
        Player playerTarget = null;
        if (target instanceof Player) {
            playerTarget = (Player)target;
        }
        this.sendMessage(this.prepareMessage(this.strCastSelf, (Player)caster, playerTarget), caster, args2, "%a", caster.getName(), "%t", targetName);
        if (playerTarget != null) {
            this.sendMessage(this.prepareMessage(this.strCastTarget, (Player)caster, playerTarget), (LivingEntity)playerTarget, args2, "%a", caster.getName(), "%t", targetName);
        }
        this.sendMessageNear(caster, playerTarget, this.prepareMessage(this.strCastOthers, (Player)caster, playerTarget), this.broadcastRange, args2);
    }

    private String prepareMessage(String message, Player caster, Player playerTarget) {
        if (message == null || message.isEmpty()) {
            return message;
        }
        message = MagicSpells.doTargetedVariableReplacements(caster, playerTarget, message);
        return message;
    }

    protected String getTargetName(LivingEntity target) {
        if (target instanceof Player) {
            return target.getName();
        }
        String name = MagicSpells.getEntityNames().get(target.getType());
        if (name != null) {
            return name;
        }
        return "unknown";
    }

    protected boolean inRange(Location loc1, Location loc2, int range) {
        return loc1.distanceSquared(loc2) < (double)(range * range);
    }

    protected void fizzle(LivingEntity livingEntity) {
        if (this.playFizzleSound && livingEntity instanceof Player) {
            ((Player)livingEntity).playEffect(livingEntity.getLocation(), Effect.EXTINGUISH, null);
        }
    }

    @Override
    protected TargetInfo<LivingEntity> getTargetedEntity(LivingEntity livingEntity, float power, boolean forceTargetPlayers, ValidTargetChecker checker) {
        if (this.targetSelf || this.validTargetList.canTargetSelf()) {
            return new TargetInfo<LivingEntity>(livingEntity, power);
        }
        return super.getTargetedEntity(livingEntity, power, forceTargetPlayers, checker);
    }

    protected Spell.PostCastAction noTarget(LivingEntity livingEntity) {
        return this.noTarget(livingEntity, this.strNoTarget);
    }

    protected Spell.PostCastAction noTarget(LivingEntity livingEntity, String message) {
        this.fizzle(livingEntity);
        this.sendMessage(message, livingEntity, MagicSpells.NULL_ARGS);
        if (this.spellOnFail != null) {
            this.spellOnFail.cast(livingEntity, 1.0f);
        }
        return this.alwaysActivate ? Spell.PostCastAction.NO_MESSAGES : Spell.PostCastAction.ALREADY_HANDLED;
    }
}

