/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.plugin.Plugin
 */
package com.nisovin.magicspells.spells;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.util.MagicConfig;
import java.util.List;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.plugin.Plugin;

public class PermissionSpell
extends InstantSpell {
    private final int duration = this.getConfigInt("duration", 0);
    private final List<String> permissionNodes = this.getConfigStringList("permission-nodes", null);

    public PermissionSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && this.duration > 0 && this.permissionNodes != null) {
            for (String node : this.permissionNodes) {
                livingEntity.addAttachment((Plugin)MagicSpells.plugin, node, true, this.duration);
            }
            this.playSpellEffects(EffectPosition.CASTER, (Entity)livingEntity);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }
}

