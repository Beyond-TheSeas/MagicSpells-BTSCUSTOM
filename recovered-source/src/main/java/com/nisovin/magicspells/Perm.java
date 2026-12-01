/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.permissions.Permissible
 */
package com.nisovin.magicspells;

import com.nisovin.magicspells.Spell;
import org.bukkit.permissions.Permissible;

public enum Perm {
    SILENT("magicspells.silent"),
    NOREAGENTS("magicspells.noreagents"),
    NOCOOLDOWN("magicspells.nocooldown"),
    NOCASTTIME("magicspells.nocasttime"),
    NOTARGET("magicspells.notarget"),
    ADVANCEDSPELLBOOK("magicspells.advanced.spellbook"),
    ADVANCED_IMBUE("magicspells.advanced.imbue"),
    CAST("magicspells.cast."),
    LEARN("magicspells.learn."),
    GRANT("magicspells.grant."),
    TEMPGRANT("magicspells.tempgrant."),
    TEACH("magicspells.teach."),
    ADVANCED("magicspells.advanced."),
    ADVANCED_LIST("magicspells.advanced.list"),
    ADVANCED_FORGET("magicspells.advanced.forget"),
    ADVANCED_SCROLL("magicspells.advanced.scroll"),
    COMMAND_HELP("magicspells.command.help"),
    COMMAND_RELOAD("magicspells.command.reload"),
    COMMAND_RELOAD_SPELLBOOK("magicspells.command.reload.spellbook"),
    COMMAND_RELOAD_EFFECTLIB("magicspells.command.reload.effectlib"),
    COMMAND_RESET_COOLDOWN("magicspells.command.resetcd"),
    COMMAND_MANA_SHOW("magicspells.command.mana.show"),
    COMMAND_MANA_RESET("magicspells.command.mana.reset"),
    COMMAND_MANA_SET_MAX("magicspells.command.mana.setmax"),
    COMMAND_MANA_ADD("magicspells.command.mana.add"),
    COMMAND_MANA_REMOVE("magicspells.command.mana.remove"),
    COMMAND_MANA_SET("magicspells.command.mana.set"),
    COMMAND_MANA_UPDATE_RANK("magicspells.command.mana.updaterank"),
    COMMAND_VARIABLE_SHOW("magicspells.command.variable.show"),
    COMMAND_VARIABLE_MODIFY("magicspells.command.variable.modify"),
    COMMAND_MAGIC_ITEM("magicspells.command.magicitem"),
    COMMAND_UTIL_DOWNLOAD("magicspells.command.util.download"),
    COMMAND_UTIL_UPDATE("magicspells.command.util.update"),
    COMMAND_UTIL_SAVE_SKIN("magicspells.command.util.saveskin"),
    COMMAND_PROFILE_REPORT("magicspells.command.profilereport"),
    COMMAND_DEBUG("magicspells.command.debug"),
    COMMAND_MAGICXP("magicspells.command.magicxp"),
    COMMAND_CAST_POWER("magicspells.command.cast.power"),
    COMMAND_CAST_SELF("magicspells.command.cast.self"),
    COMMAND_CAST_AS("magicspells.command.cast.as"),
    COMMAND_CAST_ON("magicspells.command.cast.on"),
    COMMAND_CAST_AT("magicspells.command.cast.at");

    private final String node;
    private final boolean requireOp;
    private final boolean requireNode;

    private Perm(String node) {
        this(node, false);
    }

    private Perm(String node, boolean requireOp) {
        this.node = node;
        this.requireOp = requireOp;
        this.requireNode = node != null;
    }

    public String getNode() {
        return this.node;
    }

    public String getNode(Spell spell) {
        return this.node + spell.getPermissionName();
    }

    public boolean requiresOp() {
        return this.requireOp;
    }

    public boolean requiresNode() {
        return !this.requireNode;
    }

    public boolean has(Permissible permissible) {
        if (this.requiresOp() && !permissible.isOp()) {
            return false;
        }
        return this.requiresNode() || permissible.hasPermission(this.getNode());
    }

    public boolean has(Permissible permissible, Spell spell) {
        if (this.requiresOp() && !permissible.isOp()) {
            return false;
        }
        return this.requiresNode() || permissible.hasPermission(this.getNode(spell));
    }
}

