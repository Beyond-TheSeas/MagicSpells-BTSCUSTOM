/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.castmodifiers;

import catt.snoop.magicspell112.mana.ManaChangeEvent;
import catt.snoop.magicspell112.mana.ManaListener;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.castmodifiers.CastListener;
import com.nisovin.magicspells.castmodifiers.Modifier;
import com.nisovin.magicspells.castmodifiers.TargetListener;
import com.nisovin.magicspells.events.MagicSpellsGenericPlayerEvent;
import com.nisovin.magicspells.events.SpellCastEvent;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.events.SpellTargetLocationEvent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public class ModifierSet {
    public static CastListener castListener = null;
    public static TargetListener targetListener = null;
    public static ManaListener manaListener = null;
    private final List<Modifier> modifiers = new ArrayList<Modifier>();

    public static void initializeModifierListeners() {
        boolean modifiers = false;
        boolean targetModifiers = false;
        for (Spell spell : MagicSpells.spells()) {
            if (spell.getModifiers() != null) {
                modifiers = true;
            }
            if (spell.getTargetModifiers() != null) {
                targetModifiers = true;
            }
            if (!modifiers || !targetModifiers) continue;
            break;
        }
        if (modifiers) {
            castListener = new CastListener();
            MagicSpells.registerEvents(castListener);
        }
        if (targetModifiers) {
            targetListener = new TargetListener();
            MagicSpells.registerEvents(targetListener);
        }
        if (MagicSpells.getManaHandler() != null && MagicSpells.getManaHandler().getModifiers() != null) {
            manaListener = new ManaListener();
            MagicSpells.registerEvents(manaListener);
        }
    }

    public static void unload() {
        if (castListener != null) {
            castListener.unload();
            castListener = null;
        }
        if (targetListener != null) {
            targetListener.unload();
            targetListener = null;
        }
        if (manaListener != null) {
            manaListener.unload();
            manaListener = null;
        }
    }

    public ModifierSet(List<String> data) {
        for (String s : data) {
            Modifier m = Modifier.factory(s);
            if (m != null) {
                this.modifiers.add(m);
                MagicSpells.debug(3, "    Modifier added: " + s);
                continue;
            }
            MagicSpells.error("Problem with modifier: " + s);
        }
    }

    public void apply(SpellCastEvent event) {
        for (Modifier modifier : this.modifiers) {
            boolean cont = modifier.apply(event);
            if (cont) continue;
            String msg = modifier.strModifierFailed != null ? modifier.strModifierFailed : event.getSpell().getStrModifierFailed();
            MagicSpells.sendMessage(msg, event.getCaster(), event.getSpellArgs());
            break;
        }
    }

    public void apply(ManaChangeEvent event) {
        Modifier modifier;
        boolean cont;
        Iterator<Modifier> iterator2 = this.modifiers.iterator();
        while (iterator2.hasNext() && (cont = (modifier = iterator2.next()).apply(event))) {
        }
    }

    public void apply(SpellTargetEvent event) {
        for (Modifier modifier : this.modifiers) {
            boolean cont = modifier.apply(event);
            if (cont) continue;
            if (modifier.strModifierFailed == null) break;
            MagicSpells.sendMessage(modifier.strModifierFailed, event.getCaster(), MagicSpells.NULL_ARGS);
            break;
        }
    }

    public void apply(MagicSpellsGenericPlayerEvent event) {
        Modifier modifier;
        boolean cont;
        Iterator<Modifier> iterator2 = this.modifiers.iterator();
        while (iterator2.hasNext() && (cont = (modifier = iterator2.next()).apply(event))) {
        }
    }

    public void apply(SpellTargetLocationEvent event) {
        Modifier modifier;
        boolean cont;
        Iterator<Modifier> iterator2 = this.modifiers.iterator();
        while (iterator2.hasNext() && (cont = (modifier = iterator2.next()).apply(event))) {
        }
    }

    public boolean check(LivingEntity livingEntity) {
        for (Modifier modifier : this.modifiers) {
            boolean pass = modifier.check(livingEntity);
            if (pass) continue;
            return false;
        }
        return true;
    }

    public boolean check(LivingEntity livingEntity, LivingEntity entity) {
        for (Modifier modifier : this.modifiers) {
            boolean pass = modifier.check(livingEntity, entity);
            if (pass) continue;
            return false;
        }
        return true;
    }

    public boolean check(LivingEntity livingEntity, Location location) {
        for (Modifier modifier : this.modifiers) {
            boolean pass = modifier.check(livingEntity, location);
            if (pass) continue;
            return false;
        }
        return true;
    }
}

