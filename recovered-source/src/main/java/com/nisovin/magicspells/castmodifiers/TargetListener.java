/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 */
package com.nisovin.magicspells.castmodifiers;

import com.nisovin.magicspells.castmodifiers.IModifier;
import com.nisovin.magicspells.castmodifiers.ModifierSet;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.events.SpellTargetLocationEvent;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

public class TargetListener
implements Listener {
    private List<IModifier> preModifierHooks = new CopyOnWriteArrayList<IModifier>();
    private List<IModifier> postModifierHooks = new CopyOnWriteArrayList<IModifier>();

    @EventHandler(priority=EventPriority.LOW, ignoreCancelled=true)
    public void onSpellTarget(SpellTargetEvent event) {
        ModifierSet m = event.getSpell().getTargetModifiers();
        for (IModifier premod : this.preModifierHooks) {
            if (premod.apply(event)) continue;
            return;
        }
        if (m != null) {
            m.apply(event);
        }
        for (IModifier postMod : this.postModifierHooks) {
            if (postMod.apply(event)) continue;
            return;
        }
    }

    @EventHandler(priority=EventPriority.LOW, ignoreCancelled=true)
    public void onSpellTarget(SpellTargetLocationEvent event) {
        ModifierSet m = event.getSpell().getLocationModifiers();
        for (IModifier premod : this.preModifierHooks) {
            if (premod.apply(event)) continue;
            return;
        }
        if (m != null) {
            m.apply(event);
        }
        for (IModifier postMod : this.postModifierHooks) {
            if (postMod.apply(event)) continue;
            return;
        }
    }

    public void addPreModifierHook(IModifier hook) {
        if (hook == null) {
            return;
        }
        this.preModifierHooks.add(hook);
    }

    public void addPostModifierHook(IModifier hook) {
        if (hook == null) {
            return;
        }
        this.postModifierHooks.add(hook);
    }

    public void unload() {
        this.preModifierHooks.clear();
        this.preModifierHooks = null;
        this.postModifierHooks.clear();
        this.postModifierHooks = null;
    }
}

