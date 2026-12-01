/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.EntityType
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.entity.Projectile
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.entity.EntityDamageByEntityEvent
 *  org.bukkit.event.entity.EntityShootBowEvent
 *  org.bukkit.event.entity.ProjectileHitEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.metadata.FixedMetadataValue
 *  org.bukkit.metadata.MetadataValue
 *  org.bukkit.plugin.Plugin
 */
package com.nisovin.magicspells.spells;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Spellbook;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.events.SpellCastEvent;
import com.nisovin.magicspells.events.SpellCastedEvent;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.shaded.org.apache.commons.util.FastMath;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.plugin.Plugin;

public class BowSpell
extends Spell {
    private static final String METADATA_KEY = "MSBowSpell";
    private List<String> bowNames;
    private List<String> disallowedBowNames;
    private String bowName;
    private final String spellOnShootName;
    private final String spellOnHitEntityName;
    private final String spellOnHitGroundName;
    private Subspell spellOnShoot;
    private Subspell spellOnHitEntity;
    private Subspell spellOnHitGround;
    private final boolean cancelShot;
    private final boolean useBowForce;
    private final boolean cancelShotOnFail;
    private float minimumForce;
    private float maximumForce;

    public BowSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        List<String> names = this.getConfigStringList("bow-names", null);
        if (names != null) {
            this.bowNames = new ArrayList<String>();
            names.forEach(str -> this.bowNames.add(Util.colorize(str)));
        } else {
            this.bowName = Util.colorize(this.getConfigString("bow-name", ""));
        }
        List<String> disallowedNames = this.getConfigStringList("disallowed-bow-names", null);
        if (disallowedNames != null) {
            this.disallowedBowNames = new ArrayList<String>();
            disallowedNames.forEach(str -> this.disallowedBowNames.add(Util.colorize(str)));
        }
        this.spellOnShootName = this.getConfigString("spell", "");
        this.spellOnHitEntityName = this.getConfigString("spell-on-hit-entity", "");
        this.spellOnHitGroundName = this.getConfigString("spell-on-hit-ground", "");
        this.cancelShot = this.getConfigBoolean("cancel-shot", true);
        this.useBowForce = this.getConfigBoolean("use-bow-force", true);
        this.cancelShotOnFail = this.getConfigBoolean("cancel-shot-on-fail", true);
        this.minimumForce = this.getConfigFloat("minimum-force", 0.0f);
        this.maximumForce = this.getConfigFloat("maximum-force", 0.0f);
        if (this.minimumForce < 0.0f) {
            this.minimumForce = 0.0f;
        } else if (this.minimumForce > 1.0f) {
            this.minimumForce = 1.0f;
        }
        if (this.maximumForce < 0.0f) {
            this.maximumForce = 0.0f;
        } else if (this.maximumForce > 1.0f) {
            this.maximumForce = 1.0f;
        }
    }

    @Override
    public void initialize() {
        super.initialize();
        this.spellOnShoot = this.initSubspell(this.spellOnShootName, "BowSpell '" + this.internalName + "' has an invalid spell defined!");
        this.spellOnHitEntity = this.initSubspell(this.spellOnHitEntityName, "BowSpell '" + this.internalName + "' has an invalid spell-on-hit-entity defined!");
        this.spellOnHitGround = this.initSubspell(this.spellOnHitGroundName, "BowSpell '" + this.internalName + "' has an invalid spell-on-hit-ground defined!");
        if (this.spellOnHitGround != null && !this.spellOnHitGround.isTargetedLocationSpell()) {
            MagicSpells.error("BowSpell '" + this.internalName + "' has an invalid spell-on-hit-ground defined!");
            this.spellOnHitGround = null;
        }
    }

    @Override
    public void turnOff() {
        super.turnOff();
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        return Spell.PostCastAction.ALREADY_HANDLED;
    }

    @Override
    public boolean canCastWithItem() {
        return false;
    }

    @Override
    public boolean canCastByCommand() {
        return true;
    }

    @EventHandler
    public void onArrowLaunch(EntityShootBowEvent event) {
        if (event.getEntity().getType() != EntityType.PLAYER) {
            return;
        }
        Player shooter = (Player)event.getEntity();
        ItemStack inHand = shooter.getEquipment().getItemInMainHand();
        if (inHand == null || inHand.getType() != Material.BOW) {
            return;
        }
        String name = inHand.getItemMeta().getDisplayName();
        if (this.bowNames != null && !this.bowNames.contains(name)) {
            return;
        }
        if (this.disallowedBowNames != null && this.disallowedBowNames.contains(name)) {
            return;
        }
        if (this.bowName != null && !this.bowName.isEmpty() && !this.bowName.equals(name)) {
            return;
        }
        float force = (float)(FastMath.floor(event.getForce() * 100.0f) / 100.0);
        if (this.minimumForce != 0.0f && force < this.minimumForce) {
            return;
        }
        if (this.maximumForce != 0.0f && force > this.maximumForce) {
            return;
        }
        Spellbook spellbook = MagicSpells.getSpellbook(shooter);
        if (!spellbook.hasSpell(this)) {
            return;
        }
        if (!spellbook.canCast(this)) {
            return;
        }
        if (this.onCooldown((LivingEntity)shooter)) {
            this.sendMessage(this.strOnCooldown, (LivingEntity)shooter, null, "%c", Math.round(this.getCooldown((LivingEntity)shooter)) + "");
            event.setCancelled(this.cancelShotOnFail);
            return;
        }
        if (!this.hasReagents((LivingEntity)shooter)) {
            this.sendMessage(this.strMissingReagents, (LivingEntity)shooter, null);
            event.setCancelled(this.cancelShotOnFail);
            return;
        }
        if (this.modifiers != null && !this.modifiers.check((LivingEntity)shooter)) {
            this.sendMessage(this.strModifierFailed, (LivingEntity)shooter, null);
            event.setCancelled(this.cancelShotOnFail);
            return;
        }
        SpellCastEvent castEvent = new SpellCastEvent(this, (LivingEntity)shooter, Spell.SpellCastState.NORMAL, this.useBowForce ? event.getForce() : 1.0f, null, this.cooldown, this.reagents, 0);
        EventUtil.call(castEvent);
        if (castEvent.isCancelled()) {
            return;
        }
        event.setCancelled(this.cancelShot);
        if (!this.cancelShot) {
            Entity projectile = event.getProjectile();
            projectile.setMetadata(METADATA_KEY, (MetadataValue)new FixedMetadataValue((Plugin)MagicSpells.plugin, (Object)new ArrowData(castEvent.getPower(), this.spellOnHitEntity, this.spellOnHitGround, this)));
            this.playSpellEffects(EffectPosition.PROJECTILE, event.getProjectile());
            this.playTrackingLinePatterns(EffectPosition.DYNAMIC_CASTER_PROJECTILE_LINE, shooter.getLocation(), projectile.getLocation(), (Entity)shooter, projectile);
        }
        this.setCooldown((LivingEntity)shooter, this.cooldown);
        this.removeReagents((LivingEntity)shooter);
        if (this.spellOnShoot != null) {
            this.spellOnShoot.cast((LivingEntity)shooter, castEvent.getPower());
        }
        SpellCastedEvent castedEvent = new SpellCastedEvent(this, (LivingEntity)shooter, Spell.SpellCastState.NORMAL, castEvent.getPower(), null, this.cooldown, this.reagents, Spell.PostCastAction.HANDLE_NORMALLY);
        EventUtil.call(castedEvent);
    }

    @EventHandler
    public void onArrowHitGround(ProjectileHitEvent event) {
        Projectile arrow = event.getEntity();
        if (arrow.getType() != EntityType.ARROW) {
            return;
        }
        List metas = arrow.getMetadata(METADATA_KEY);
        if (metas == null || metas.isEmpty()) {
            return;
        }
        Block block = event.getHitBlock();
        if (block == null) {
            return;
        }
        for (MetadataValue meta : metas) {
            ArrowData data = (ArrowData)meta.value();
            if (data == null || data.groundSpell == null) continue;
            MagicSpells.scheduleDelayedTask(() -> {
                Player shooter = (Player)arrow.getShooter();
                if (data.casted) {
                    return;
                }
                if (data.spell.getLocationModifiers() != null && !data.spell.getLocationModifiers().check((LivingEntity)shooter, block.getLocation())) {
                    MagicSpells.sendMessage(data.spell.getStrModifierFailed(), (LivingEntity)shooter, null);
                    return;
                }
                data.groundSpell.castAtLocation((LivingEntity)shooter, arrow.getLocation(), data.power);
                data.casted = true;
                arrow.removeMetadata(METADATA_KEY, (Plugin)MagicSpells.plugin);
            }, 0);
            break;
        }
        arrow.remove();
    }

    @EventHandler(ignoreCancelled=true)
    public void onArrowHitEntity(EntityDamageByEntityEvent event) {
        if (event.getDamager().getType() != EntityType.ARROW) {
            return;
        }
        if (!(event.getEntity() instanceof LivingEntity)) {
            return;
        }
        Projectile arrow = (Projectile)event.getDamager();
        List metas = arrow.getMetadata(METADATA_KEY);
        if (metas == null || metas.isEmpty()) {
            return;
        }
        Player shooter = (Player)arrow.getShooter();
        LivingEntity target = (LivingEntity)event.getEntity();
        for (MetadataValue meta : metas) {
            ArrowData data = (ArrowData)meta.value();
            if (data == null || data.casted || data.entitySpell == null) continue;
            SpellTargetEvent targetEvent = new SpellTargetEvent(this, (LivingEntity)shooter, target, data.power);
            EventUtil.call(targetEvent);
            if (targetEvent.isCancelled()) {
                event.setCancelled(true);
                continue;
            }
            if (data.entitySpell.isTargetedEntityFromLocationSpell()) {
                data.entitySpell.castAtEntityFromLocation((LivingEntity)shooter, target.getLocation(), target, targetEvent.getPower());
            } else if (data.entitySpell.isTargetedLocationSpell()) {
                data.entitySpell.castAtLocation((LivingEntity)shooter, target.getLocation(), targetEvent.getPower());
            } else if (data.entitySpell.isTargetedEntitySpell()) {
                data.entitySpell.castAtEntity((LivingEntity)shooter, target, targetEvent.getPower());
            }
            data.casted = true;
            break;
        }
        arrow.removeMetadata(METADATA_KEY, (Plugin)MagicSpells.plugin);
        arrow.remove();
    }

    private static class ArrowData {
        private final float power;
        private boolean casted = false;
        private final Spell spell;
        private final Subspell entitySpell;
        private final Subspell groundSpell;

        ArrowData(float power, Subspell entitySpell, Subspell groundSpell, Spell spell) {
            this.power = power;
            this.entitySpell = entitySpell;
            this.groundSpell = groundSpell;
            this.spell = spell;
        }
    }
}

