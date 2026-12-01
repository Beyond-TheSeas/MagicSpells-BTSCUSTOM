/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.spells.instant;

import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.PlayerNameUtils;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class EnderchestSpell
extends InstantSpell
implements TargetedEntitySpell {
    public EnderchestSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            Player player = (Player)livingEntity;
            if (args2 != null && args2.length == 1 && player.hasPermission("magicspells.advanced." + this.internalName)) {
                Player target = PlayerNameUtils.getPlayer(args2[0]);
                if (target == null) {
                    player.sendMessage("Invalid player target");
                    return Spell.PostCastAction.ALREADY_HANDLED;
                }
                player.openInventory(target.getEnderChest());
            } else {
                player.openInventory(player.getEnderChest());
            }
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (!(target instanceof Player)) {
            return false;
        }
        if (!(caster instanceof Player)) {
            return false;
        }
        ((Player)caster).openInventory(((Player)target).getEnderChest());
        return false;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        return false;
    }
}

