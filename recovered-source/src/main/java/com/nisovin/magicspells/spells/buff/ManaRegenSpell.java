/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 */
package com.nisovin.magicspells.spells.buff;

import catt.snoop.magicspell112.mana.ManaChangeEvent;
import catt.snoop.magicspell112.mana.ManaChangeReason;
import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.util.MagicConfig;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;

public class ManaRegenSpell
extends BuffSpell {
    private final Set<UUID> regeners;
    private final int regenModAmt = this.getConfigInt("regen-mod-amt", 3);

    public ManaRegenSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.regeners = new HashSet<UUID>();
    }

    @Override
    public boolean castBuff(LivingEntity entity, float power, String[] args2) {
        this.regeners.add(entity.getUniqueId());
        return true;
    }

    @Override
    public boolean isActive(LivingEntity entity) {
        return this.regeners.contains(entity.getUniqueId());
    }

    @Override
    public void turnOffBuff(LivingEntity entity) {
        this.regeners.remove(entity.getUniqueId());
    }

    @Override
    protected void turnOff() {
        this.regeners.clear();
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void onManaRegenTick(ManaChangeEvent event) {
        Player pl = event.getPlayer();
        if (this.isExpired((LivingEntity)pl)) {
            this.turnOff((LivingEntity)pl);
            return;
        }
        if (!this.isActive((LivingEntity)pl)) {
            return;
        }
        if (!event.getReason().equals((Object)ManaChangeReason.REGEN)) {
            return;
        }
        int newAmt = event.getNewAmount() + this.regenModAmt;
        if (newAmt > event.getMaxMana()) {
            newAmt = event.getMaxMana();
        } else if (newAmt < 0) {
            newAmt = 0;
        }
        this.addUseAndChargeCost((LivingEntity)pl);
        event.setNewAmount(newAmt);
    }
}

