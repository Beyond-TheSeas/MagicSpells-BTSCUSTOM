/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Effect
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.MagicSpellsBlockBreakEvent;
import com.nisovin.magicspells.events.SpellTargetLocationEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.util.Vector;

public class ZapSpell
extends TargetedSpell
implements TargetedLocationSpell {
    private Set<Material> allowedBlockTypes;
    private Set<Material> disallowedBlockTypes;
    private final String strCantZap;
    private final boolean dropBlock;
    private final boolean dropNormal;
    private final boolean checkPlugins;
    private final boolean playBreakEffect;

    public ZapSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        List<String> disallowed;
        List<String> allowed = this.getConfigStringList("allowed-block-types", null);
        if (allowed != null) {
            this.allowedBlockTypes = EnumSet.noneOf(Material.class);
            for (String s : allowed) {
                Material m = Util.getMaterial(s);
                if (m == null) continue;
                this.allowedBlockTypes.add(m);
            }
        }
        if ((disallowed = this.getConfigStringList("disallowed-block-types", Arrays.asList("bedrock", "lava", "water"))) != null) {
            this.disallowedBlockTypes = EnumSet.noneOf(Material.class);
            for (String s : disallowed) {
                Material m = Util.getMaterial(s);
                if (m == null) continue;
                this.disallowedBlockTypes.add(m);
            }
        }
        this.strCantZap = this.getConfigString("str-cant-zap", "");
        this.dropBlock = this.getConfigBoolean("drop-block", false);
        this.dropNormal = this.getConfigBoolean("drop-normal", true);
        this.checkPlugins = this.getConfigBoolean("check-plugins", true);
        this.playBreakEffect = this.getConfigBoolean("play-break-effect", true);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity caster, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && caster instanceof Player) {
            Object target;
            try {
                target = this.getTargetedBlock(caster, power);
            }
            catch (IllegalStateException e) {
                target = null;
            }
            if (target != null) {
                SpellTargetLocationEvent event = new SpellTargetLocationEvent(this, caster, target.getLocation(), power);
                EventUtil.call(event);
                target = event.isCancelled() ? null : event.getTargetLocation().getBlock();
            }
            if (target == null) {
                return this.noTarget(caster, this.strCantZap);
            }
            if (!this.canZap((Block)target)) {
                return this.noTarget(caster, this.strCantZap);
            }
            boolean ok = this.zap((Block)target, (Player)caster);
            if (!ok) {
                return this.noTarget(caster, this.strCantZap);
            }
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        if (!(caster instanceof Player)) {
            return false;
        }
        Block block = target.getBlock();
        if (this.canZap(block)) {
            this.zap(block, (Player)caster);
            return true;
        }
        Vector v = target.getDirection();
        block = target.clone().add(v).getBlock();
        if (this.canZap(block)) {
            this.zap(block, (Player)caster);
            return true;
        }
        return false;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        Block block = target.getBlock();
        if (this.canZap(block)) {
            this.zap(block, null);
            return true;
        }
        return false;
    }

    private boolean zap(Block target, Player player) {
        boolean playerNull;
        boolean bl = playerNull = player == null;
        if (this.checkPlugins && !playerNull) {
            MagicSpellsBlockBreakEvent event = new MagicSpellsBlockBreakEvent(target, player);
            MagicSpells.plugin.getServer().getPluginManager().callEvent((Event)event);
            if (event.isCancelled()) {
                return false;
            }
        }
        if (this.dropBlock) {
            if (this.dropNormal) {
                target.breakNaturally();
            } else {
                target.getWorld().dropItemNaturally(target.getLocation(), target.getState().getData().toItemStack(1));
            }
        }
        if (this.playBreakEffect) {
            target.getWorld().playEffect(target.getLocation(), Effect.STEP_SOUND, (Object)target.getType());
        }
        if (!playerNull) {
            this.playSpellEffects(EffectPosition.CASTER, (Entity)player);
        }
        this.playSpellEffects(EffectPosition.TARGET, target.getLocation());
        if (!playerNull) {
            this.playSpellEffectsTrail(player.getLocation(), target.getLocation());
        }
        target.setType(Material.AIR);
        return true;
    }

    private boolean canZap(Block target) {
        Material type = target.getType();
        if (this.disallowedBlockTypes.contains(type)) {
            return false;
        }
        if (this.allowedBlockTypes.isEmpty()) {
            return true;
        }
        return this.allowedBlockTypes.contains(type);
    }
}

