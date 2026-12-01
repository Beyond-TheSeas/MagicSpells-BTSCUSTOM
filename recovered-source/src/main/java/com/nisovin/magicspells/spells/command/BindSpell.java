/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.spells.command;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Spellbook;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.CommandSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.CastItem;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class BindSpell
extends CommandSpell {
    private Set<CastItem> bindableItems;
    private Set<Spell> allowedSpells;
    private final boolean allowBindToFist;
    private final String strUsage;
    private final String strNoSpell;
    private final String strCantBindItem;
    private final String strCantBindSpell;
    private final String strSpellCantBind;

    public BindSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        List<String> allowedSpellNames;
        List<String> bindables = this.getConfigStringList("bindable-items", null);
        if (bindables != null) {
            this.bindableItems = new HashSet<CastItem>();
            for (String s : bindables) {
                this.bindableItems.add(new CastItem(s));
            }
        }
        if ((allowedSpellNames = this.getConfigStringList("allowed-spells", null)) != null && !allowedSpellNames.isEmpty()) {
            this.allowedSpells = new HashSet<Spell>();
            for (String name : allowedSpellNames) {
                Spell s = MagicSpells.getSpellByInternalName(name);
                if (s != null) {
                    this.allowedSpells.add(s);
                    continue;
                }
                MagicSpells.plugin.getLogger().warning("Invalid spell listed: " + name);
            }
        }
        this.allowBindToFist = this.getConfigBoolean("allow-bind-to-fist", false);
        this.strUsage = this.getConfigString("str-usage", "You must specify a spell name and hold an item in your hand.");
        this.strNoSpell = this.getConfigString("str-no-spell", "You do not know a spell by that name.");
        this.strCantBindItem = this.getConfigString("str-cant-bind-item", "That spell cannot be bound to that item.");
        this.strCantBindSpell = this.getConfigString("str-cant-bind-spell", "That spell cannot be bound to an item.");
        this.strSpellCantBind = this.getConfigString("str-spell-cant-bind", "That spell cannot be bound like this.");
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            Player player = (Player)livingEntity;
            if (args2 == null || args2.length == 0) {
                this.sendMessage(this.strUsage, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            Spell spell = MagicSpells.getSpellByInGameName(Util.arrayJoin(args2, ' '));
            Spellbook spellbook = MagicSpells.getSpellbook(player);
            if (spell == null || spellbook == null) {
                this.sendMessage(this.strNoSpell, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            if (!spellbook.hasSpell(spell)) {
                this.sendMessage(this.strNoSpell, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            if (!spell.canCastWithItem()) {
                this.sendMessage(this.strCantBindSpell, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            if (this.allowedSpells != null && !this.allowedSpells.contains(spell)) {
                this.sendMessage(this.strSpellCantBind, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            CastItem castItem = new CastItem(player.getEquipment().getItemInMainHand());
            MagicSpells.debug(3, "Trying to bind spell '" + spell.getInternalName() + "' to cast item " + castItem + "...");
            if (BlockUtils.isAir(castItem.getType()) && !this.allowBindToFist) {
                this.sendMessage(this.strCantBindItem, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            if (this.bindableItems != null && !this.bindableItems.contains(castItem)) {
                this.sendMessage(this.strCantBindItem, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            if (!spell.canBind(castItem)) {
                String msg = spell.getCantBindError();
                if (msg == null) {
                    msg = this.strCantBindItem;
                }
                this.sendMessage(msg, (LivingEntity)player, args2);
                return Spell.PostCastAction.NO_MESSAGES;
            }
            MagicSpells.debug(3, "    Performing bind...");
            spellbook.addCastItem(spell, castItem);
            spellbook.save();
            MagicSpells.debug(3, "    Bind successful.");
            this.sendMessage(this.strCastSelf, (LivingEntity)player, args2, "%s", spell.getName());
            this.playSpellEffects(EffectPosition.CASTER, (Entity)player);
            return Spell.PostCastAction.NO_MESSAGES;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castFromConsole(CommandSender sender, String[] args2) {
        return false;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String partial) {
        if (sender instanceof Player && !partial.contains(" ")) {
            return this.tabCompleteSpellName(sender, partial);
        }
        return null;
    }
}

