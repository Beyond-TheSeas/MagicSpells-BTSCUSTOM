/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.TNTPrimed
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.entity.EntityExplodeEvent
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.util.Vector;

public class SpawnTntSpell
extends TargetedSpell
implements TargetedLocationSpell {
    private final Map<Integer, TntInfo> tnts;
    private final int fuse = this.getConfigInt("fuse", 20);
    private final float velocity = this.getConfigFloat("velocity", 0.0f);
    private final float upVelocity = this.getConfigFloat("up-velocity", this.velocity);
    private final boolean cancelGravity = this.getConfigBoolean("cancel-gravity", false);
    private final boolean cancelExplosion = this.getConfigBoolean("cancel-explosion", false);
    private final boolean preventBlockDamage = this.getConfigBoolean("prevent-block-damage", false);
    private final String spellToCastName = this.getConfigString("spell", "");
    private Subspell spellToCast;

    public SpawnTntSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.tnts = new HashMap<Integer, TntInfo>();
    }

    @Override
    public void initialize() {
        super.initialize();
        this.spellToCast = new Subspell(this.spellToCastName);
        if (!this.spellToCast.process() || !this.spellToCast.isTargetedLocationSpell()) {
            if (!this.spellToCastName.isEmpty()) {
                MagicSpells.error("SpawnTntSpell '" + this.internalName + "' has an invalid spell defined!");
            }
            this.spellToCast = null;
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity caster, Spell.SpellCastState state, float power, String[] args2) {
        List<Block> blocks;
        if (state == Spell.SpellCastState.NORMAL && (blocks = this.getLastTwoTargetedBlocks(caster, power)).size() == 2 && !blocks.get(0).getType().isSolid() && blocks.get(1).getType().isSolid()) {
            Location loc = blocks.get(0).getLocation().add(0.5, 0.5, 0.5);
            loc.setDirection(caster.getLocation().getDirection());
            this.spawnTnt(caster, power, loc);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        this.spawnTnt(caster, power, target.clone().add(0.5, 0.5, 0.5));
        return true;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        this.spawnTnt(null, power, target.clone().add(0.5, 0.5, 0.5));
        return true;
    }

    private void spawnTnt(LivingEntity caster, float power, Location loc) {
        TNTPrimed tnt = (TNTPrimed)loc.getWorld().spawn(loc, TNTPrimed.class);
        if (this.cancelGravity) {
            tnt.setGravity(false);
        }
        this.playSpellEffects(EffectPosition.PROJECTILE, (Entity)tnt);
        this.playTrackingLinePatterns(EffectPosition.DYNAMIC_CASTER_PROJECTILE_LINE, caster.getLocation(), tnt.getLocation(), (Entity)caster, (Entity)tnt);
        tnt.setFuseTicks(this.fuse);
        if (this.velocity > 0.0f) {
            tnt.setVelocity(loc.getDirection().normalize().setY(0).multiply(this.velocity).setY(this.upVelocity));
        } else if (this.upVelocity > 0.0f) {
            tnt.setVelocity(new Vector(0.0f, this.upVelocity, 0.0f));
        }
        this.tnts.put(tnt.getEntityId(), new TntInfo(caster, power));
    }

    @EventHandler
    public void onEntityExplode(EntityExplodeEvent event) {
        TntInfo info = this.tnts.remove(event.getEntity().getEntityId());
        if (info == null) {
            return;
        }
        if (this.cancelExplosion) {
            event.setCancelled(true);
            event.getEntity().remove();
        }
        if (this.preventBlockDamage) {
            event.blockList().clear();
            event.setYield(0.0f);
        }
        for (Block b : event.blockList()) {
            this.playSpellEffects(EffectPosition.BLOCK_DESTRUCTION, b.getLocation());
        }
        if (this.spellToCast == null) {
            return;
        }
        if (info.caster == null) {
            return;
        }
        if (!info.caster.isValid()) {
            return;
        }
        if (info.caster.isDead()) {
            return;
        }
        this.spellToCast.castAtLocation(info.caster, event.getEntity().getLocation(), info.power);
    }

    private static class TntInfo {
        private final LivingEntity caster;
        private final float power;

        private TntInfo(LivingEntity caster, float power) {
            this.caster = caster;
            this.power = power;
        }
    }
}

