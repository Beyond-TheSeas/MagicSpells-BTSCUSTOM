/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class SlotSelectSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private boolean isVariable = false;
    private String variable;
    private int slot;
    private final boolean ignoreSlotBounds;

    public SlotSelectSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        if (this.isConfigString("slot")) {
            this.isVariable = true;
            this.variable = this.getConfigString("slot", null);
        } else {
            this.slot = this.getConfigInt("slot", 0);
        }
        this.ignoreSlotBounds = this.getConfigBoolean("ignore-slot-bounds", false);
    }

    @Override
    public void initializeVariables() {
        super.initializeVariables();
        if (this.isVariable && (this.variable == null || this.variable.isEmpty() || MagicSpells.getVariableManager().getVariable(this.variable) == null)) {
            MagicSpells.error("SlotSelectSpell '" + this.internalName + "' has an invalid variable specified in 'slot'!");
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            TargetInfo<Player> targetInfo = this.getTargetedPlayer(livingEntity, power);
            if (targetInfo == null) {
                return this.noTarget(livingEntity);
            }
            Player target = targetInfo.getTarget();
            if (target == null) {
                return this.noTarget(livingEntity);
            }
            this.slotChange((LivingEntity)target);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        return this.slotChange(target);
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        return this.slotChange(target);
    }

    private boolean slotChange(LivingEntity target) {
        block7: {
            if (!(target instanceof Player)) {
                return false;
            }
            Player player = (Player)target;
            int newSlot = -1;
            if (this.isVariable) {
                if (this.variable == null || this.variable.isEmpty() || MagicSpells.getVariableManager().getVariable(this.variable) == null) {
                    MagicSpells.error("SlotSelectSpell '" + this.internalName + "' has an invalid variable specified in 'slot'!");
                } else {
                    newSlot = (int)Math.round(MagicSpells.getVariableManager().getValue(this.variable, player));
                }
            } else {
                newSlot = this.slot;
            }
            try {
                player.getInventory().setHeldItemSlot(newSlot);
            }
            catch (IllegalArgumentException e) {
                if (this.ignoreSlotBounds) break block7;
                MagicSpells.error("SlotSelectSpell '" + this.internalName + "' attempted to set to a slot outside bounds (0-8)! If this is intended, set 'ignore-slot-bounds' to true.");
            }
        }
        return true;
    }
}

