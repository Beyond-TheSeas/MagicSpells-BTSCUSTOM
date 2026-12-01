/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.entity.Vehicle
 */
package com.nisovin.magicspells.spells.instant;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.instant.MarkSpell;
import com.nisovin.magicspells.util.LocationUtil;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.PlayerNameUtils;
import io.papermc.lib.PaperLib;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Vehicle;

public class RecallSpell
extends InstantSpell
implements TargetedEntitySpell {
    private final double maxRange = this.getConfigDouble("max-range", 0.0);
    private final boolean useBedLocation = this.getConfigBoolean("use-bed-location", false);
    private final boolean allowCrossWorld = this.getConfigBoolean("allow-cross-world", true);
    private final String strNoMark = this.getConfigString("str-no-mark", "You have no mark to recall to.");
    private final String strTooFar = this.getConfigString("str-too-far", "You mark is too far away.");
    private final String strOtherWorld = this.getConfigString("str-other-world", "Your mark is in another world.");
    private final String strRecallFailed = this.getConfigString("str-recall-failed", "Could not recall.");
    private MarkSpell markSpell;
    private final String markSpellName = this.getConfigString("mark-spell", "mark");

    public RecallSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public void initialize() {
        super.initialize();
        Spell spell = MagicSpells.getSpellByInternalName(this.markSpellName);
        if (spell instanceof MarkSpell) {
            this.markSpell = (MarkSpell)spell;
        } else {
            MagicSpells.error("RecallSpell '" + this.internalName + "' has an invalid mark-spell defined!");
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            boolean canTeleport;
            Location markLocation = null;
            if (args2 != null && args2.length == 1 && livingEntity.hasPermission("magicspells.advanced." + this.internalName)) {
                Location loc;
                Player target = PlayerNameUtils.getPlayer(args2[0]);
                if (this.useBedLocation && target != null) {
                    markLocation = target.getBedSpawnLocation();
                } else if (this.markSpell != null && (loc = this.markSpell.getEffectiveMark(target != null ? target.getName().toLowerCase() : args2[0].toLowerCase())) != null) {
                    markLocation = loc;
                }
            } else {
                markLocation = this.getRecallLocation(livingEntity);
            }
            if (markLocation == null) {
                this.sendMessage(this.strNoMark, livingEntity, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            if (!this.allowCrossWorld && !LocationUtil.isSameWorld(markLocation, livingEntity.getLocation())) {
                this.sendMessage(this.strOtherWorld, livingEntity, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            if (this.maxRange > 0.0 && markLocation.toVector().distanceSquared(livingEntity.getLocation().toVector()) > this.maxRange * this.maxRange) {
                this.sendMessage(this.strTooFar, livingEntity, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            Location from = livingEntity.getLocation();
            boolean bl = canTeleport = !(livingEntity instanceof Vehicle) && !livingEntity.isDead();
            if (!canTeleport) {
                MagicSpells.error("Recall teleport blocked for " + livingEntity.getName());
                this.sendMessage(this.strRecallFailed, livingEntity, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            PaperLib.teleportAsync((Entity)livingEntity, markLocation);
            this.playSpellEffects(EffectPosition.CASTER, from);
            this.playSpellEffects(EffectPosition.TARGET, markLocation);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        Location mark = this.getRecallLocation(caster);
        if (mark == null) {
            return false;
        }
        PaperLib.teleportAsync((Entity)target, mark);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        return false;
    }

    private Location getRecallLocation(LivingEntity caster) {
        if (this.useBedLocation && caster instanceof Player) {
            return ((Player)caster).getBedSpawnLocation();
        }
        if (this.markSpell == null) {
            return null;
        }
        return this.markSpell.getEffectiveMark(caster);
    }
}

