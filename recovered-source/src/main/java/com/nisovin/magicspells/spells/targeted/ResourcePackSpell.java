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
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class ResourcePackSpell
extends TargetedSpell {
    private static final int HASH_LENGTH = 20;
    private final String url = this.getConfigString("url", null);
    private byte[] hash = null;

    public ResourcePackSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        String hashString = this.getConfigString("hash", null);
        if (hashString != null) {
            this.hash = ResourcePackSpell.hexStringToByteArray(hashString);
            if (this.hash.length != 20) {
                MagicSpells.error("Incorrect length for resource pack hash: " + this.hash.length);
                MagicSpells.error("Avoiding use of the hash to avoid further problems.");
                this.hash = null;
            }
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            Player player = (Player)livingEntity;
            TargetInfo<Player> target = this.getTargetedPlayer((LivingEntity)player, power);
            Player targetPlayer = target.getTarget();
            if (targetPlayer == null) {
                return this.noTarget((LivingEntity)player);
            }
            this.sendResourcePack(player);
            return Spell.PostCastAction.HANDLE_NORMALLY;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    private void sendResourcePack(Player player) {
        if (this.hash == null) {
            player.setResourcePack(this.url);
        } else {
            player.setResourcePack(this.url, this.hash);
        }
    }

    private static byte[] hexStringToByteArray(String s) {
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte)((Character.digit(s.charAt(i), 16) << 4) + Character.digit(s.charAt(i + 1), 16));
        }
        return data;
    }
}

