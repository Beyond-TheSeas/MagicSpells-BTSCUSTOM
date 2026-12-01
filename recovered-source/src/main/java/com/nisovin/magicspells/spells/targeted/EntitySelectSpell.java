/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.player.PlayerQuitEvent
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerQuitEvent;

public class EntitySelectSpell
extends TargetedSpell {
    private Map<UUID, WeakReference<LivingEntity>> targets = new HashMap<UUID, WeakReference<LivingEntity>>();

    public EntitySelectSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> targetInfo = this.getTargetedEntity(livingEntity, power);
            if (targetInfo == null || targetInfo.getTarget() == null) {
                return this.noTarget(livingEntity);
            }
            this.targets.put(livingEntity.getUniqueId(), new WeakReference<LivingEntity>(targetInfo.getTarget()));
            this.sendMessages(livingEntity, targetInfo.getTarget(), args2);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public void turnOff() {
        super.turnOff();
        this.targets.clear();
        this.targets = null;
    }

    public LivingEntity getTarget(Player player) {
        UUID id = player.getUniqueId();
        if (!this.targets.containsKey(id)) {
            return null;
        }
        WeakReference<LivingEntity> ref = this.targets.get(id);
        if (ref == null) {
            this.targets.remove(id);
            return null;
        }
        return (LivingEntity)ref.get();
    }

    private void remove(Player player) {
        this.targets.remove(player.getUniqueId());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        this.remove(event.getPlayer());
    }
}

