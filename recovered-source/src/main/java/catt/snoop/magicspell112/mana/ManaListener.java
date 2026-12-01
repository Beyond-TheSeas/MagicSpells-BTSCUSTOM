/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 */
package catt.snoop.magicspell112.mana;

import catt.snoop.magicspell112.mana.ManaChangeEvent;
import catt.snoop.magicspell112.mana.ManaChangeReason;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.castmodifiers.IModifier;
import com.nisovin.magicspells.castmodifiers.ModifierSet;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

public class ManaListener
implements Listener {
    private List<IModifier> preModifierHooks = new CopyOnWriteArrayList<IModifier>();
    private List<IModifier> postModifierHooks = new CopyOnWriteArrayList<IModifier>();

    @EventHandler(priority=EventPriority.LOW)
    public void onManaRegen(ManaChangeEvent event) {
        if (event.getReason() != ManaChangeReason.REGEN) {
            return;
        }
        ModifierSet modifiers = MagicSpells.getManaHandler().getModifiers();
        for (IModifier preMod : this.preModifierHooks) {
            if (preMod.apply(event)) continue;
            return;
        }
        if (modifiers != null) {
            modifiers.apply(event);
        }
        for (IModifier postMod : this.postModifierHooks) {
            if (postMod.apply(event)) continue;
            return;
        }
    }

    public void unload() {
        this.preModifierHooks.clear();
        this.preModifierHooks = null;
        this.postModifierHooks.clear();
        this.postModifierHooks = null;
    }
}

