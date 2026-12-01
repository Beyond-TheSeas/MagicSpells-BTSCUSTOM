/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.util;

import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.util.MagicConfig;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SpellFilter {
    private Set<String> allowedSpells = null;
    private Set<String> blacklistedSpells = null;
    private Set<String> allowedTags = null;
    private Set<String> disallowedTags = null;
    private final boolean defaultReturn;
    private boolean emptyFilter = false;

    public SpellFilter(List<String> allowedSpells, List<String> blacklistedSpells, List<String> allowedTags, List<String> disallowedTags) {
        if (allowedSpells != null && !allowedSpells.isEmpty()) {
            this.allowedSpells = new HashSet<String>(allowedSpells);
        }
        if (blacklistedSpells != null && !blacklistedSpells.isEmpty()) {
            this.blacklistedSpells = new HashSet<String>(blacklistedSpells);
        }
        if (allowedTags != null && !allowedTags.isEmpty()) {
            this.allowedTags = new HashSet<String>(allowedTags);
        }
        if (disallowedTags != null && !disallowedTags.isEmpty()) {
            this.disallowedTags = new HashSet<String>(disallowedTags);
        }
        this.defaultReturn = this.determineDefaultValue();
    }

    private boolean determineDefaultValue() {
        if (this.allowedTags != null) {
            return false;
        }
        if (this.allowedSpells != null) {
            return false;
        }
        if (this.disallowedTags != null) {
            return true;
        }
        if (this.blacklistedSpells != null) {
            return true;
        }
        this.emptyFilter = true;
        return true;
    }

    public boolean check(Spell spell) {
        if (spell == null) {
            return false;
        }
        if (this.emptyFilter) {
            return true;
        }
        if (this.allowedSpells != null && this.allowedSpells.contains(spell.getInternalName())) {
            return true;
        }
        if (this.blacklistedSpells != null && this.blacklistedSpells.contains(spell.getInternalName())) {
            return false;
        }
        if (this.disallowedTags != null) {
            for (String tag : this.disallowedTags) {
                if (!spell.hasTag(tag)) continue;
                return false;
            }
        }
        if (this.allowedTags != null) {
            for (String tag : this.allowedTags) {
                if (!spell.hasTag(tag)) continue;
                return true;
            }
        }
        return this.defaultReturn;
    }

    public static SpellFilter fromConfig(MagicConfig config, String basePath) {
        basePath = basePath + '.';
        List<String> spells = config.getStringList(basePath + "spells", null);
        List<String> deniedSpells = config.getStringList(basePath + "denied-spells", null);
        List<String> tagList = config.getStringList(basePath + "spell-tags", null);
        List<String> deniedTagList = config.getStringList(basePath + "denied-spell-tags", null);
        return new SpellFilter(spells, deniedSpells, tagList, deniedTagList);
    }
}

