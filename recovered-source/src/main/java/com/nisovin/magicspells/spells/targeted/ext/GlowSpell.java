/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.LinkedListMultimap
 *  com.google.common.collect.Multimap
 *  org.bukkit.Bukkit
 *  org.bukkit.ChatColor
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  ru.xezard.glow.data.glow.Glow
 *  ru.xezard.glow.data.glow.IGlow
 *  ru.xezard.glow.data.glow.manager.GlowsManager
 */
package com.nisovin.magicspells.spells.targeted.ext;

import com.google.common.collect.LinkedListMultimap;
import com.google.common.collect.Multimap;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import ru.xezard.glow.data.glow.Glow;
import ru.xezard.glow.data.glow.IGlow;
import ru.xezard.glow.data.glow.manager.GlowsManager;

public class GlowSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private static int counter = 0;
    private final Multimap<UUID, UUID> glowing = LinkedListMultimap.create();
    private final Set<UUID> glowingUnpaired = new HashSet<UUID>();
    private final boolean toggle = this.getConfigBoolean("toggle", false);
    private final int duration = this.getConfigInt("duration", 0);
    private final boolean clientSide = this.getConfigBoolean("client-side", false);
    private final boolean visibleToTarget = this.getConfigBoolean("visible-to-target", false);
    private ChatColor color;

    public GlowSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        String colorName = this.getConfigString("color", "");
        try {
            this.color = ChatColor.valueOf((String)colorName.toUpperCase());
        }
        catch (IllegalArgumentException ignored) {
            this.color = ChatColor.WHITE;
            MagicSpells.log("GlowSpell '" + this.internalName + "' has an invalid color defined': " + colorName);
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            Player caster = (Player)livingEntity;
            TargetInfo<LivingEntity> targetInfo = this.getTargetedEntity((LivingEntity)caster, power);
            if (targetInfo == null) {
                return this.noTarget((LivingEntity)caster);
            }
            LivingEntity target = targetInfo.getTarget();
            this.sendMessages((LivingEntity)caster, target, args2);
            this.glow(caster, target, targetInfo.getPower());
            return Spell.PostCastAction.NO_MESSAGES;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (!this.validTargetList.canTarget(caster, (Entity)target)) {
            return false;
        }
        this.glow(caster instanceof Player ? (Player)caster : null, target, power);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        if (!this.validTargetList.canTarget((Entity)target)) {
            return false;
        }
        this.glow(null, target, power);
        return true;
    }

    @Override
    public void turnOff() {
        for (Map.Entry entry : new HashSet(this.glowing.entries())) {
            Entity entity;
            Player player = Bukkit.getPlayer((UUID)((UUID)entry.getKey()));
            if (player == null || (entity = Bukkit.getEntity((UUID)((UUID)entry.getValue()))) == null) continue;
            this.removeGlow(player, entity);
        }
        for (UUID uuid : new HashSet<UUID>(this.glowingUnpaired)) {
            Entity entity = Bukkit.getEntity((UUID)uuid);
            if (entity == null) continue;
            this.removeGlow(null, entity);
        }
    }

    private boolean isGlowing(LivingEntity entity) {
        UUID uuid = entity.getUniqueId();
        return this.glowing.containsValue((Object)uuid) || this.glowingUnpaired.contains(uuid);
    }

    private void glow(Player caster, LivingEntity target, float power) {
        int duration = Math.round((float)this.duration * power);
        UUID uuid = target.getUniqueId();
        if (this.isGlowing(target)) {
            this.removeGlow(caster, (Entity)target);
            if (this.toggle) {
                return;
            }
        }
        Collection<Player> watchers = this.getWatchers(caster, (Entity)target);
        Glow glow = Glow.builder().name(String.valueOf(counter++)).color(this.color).build();
        glow.addHolders(new Entity[]{target});
        glow.display(watchers);
        if (counter == Integer.MAX_VALUE) {
            counter = 0;
        }
        if (caster == null) {
            this.glowingUnpaired.add(uuid);
        } else {
            this.glowing.put((Object)caster.getUniqueId(), (Object)uuid);
        }
        if (duration > 0) {
            MagicSpells.scheduleDelayedTask(() -> this.removeGlow(caster, (Entity)target), duration);
        }
        if (caster == null) {
            this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
        } else {
            this.playSpellEffects((Entity)caster, (Entity)target);
        }
        this.playSpellEffectsBuff((Entity)target, entity -> entity instanceof LivingEntity && this.isGlowing((LivingEntity)entity));
    }

    private void removeGlow(Player caster, Entity target) {
        GlowsManager.getInstance().getGlowByEntity(target).ifPresent(IGlow::destroy);
        UUID uuid = target.getUniqueId();
        if (caster == null) {
            this.glowingUnpaired.remove(uuid);
        } else {
            this.glowing.remove((Object)caster.getUniqueId(), (Object)uuid);
        }
    }

    private Collection<Player> getWatchers(Player caster, Entity target) {
        ArrayList<Player> watchers = new ArrayList<Player>();
        if (!this.clientSide) {
            watchers.addAll(Bukkit.getOnlinePlayers());
        } else if (caster != null) {
            watchers.add(caster);
        }
        if (this.visibleToTarget && target instanceof Player) {
            watchers.add((Player)target);
        }
        return watchers;
    }
}

