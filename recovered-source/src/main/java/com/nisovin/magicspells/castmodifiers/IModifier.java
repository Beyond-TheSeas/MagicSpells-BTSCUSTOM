/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.castmodifiers;

import catt.snoop.magicspell112.mana.ManaChangeEvent;
import com.nisovin.magicspells.events.MagicSpellsGenericPlayerEvent;
import com.nisovin.magicspells.events.SpellCastEvent;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.events.SpellTargetLocationEvent;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public interface IModifier {
    public boolean apply(SpellCastEvent var1);

    public boolean apply(ManaChangeEvent var1);

    public boolean apply(SpellTargetEvent var1);

    public boolean apply(SpellTargetLocationEvent var1);

    public boolean apply(MagicSpellsGenericPlayerEvent var1);

    public boolean check(LivingEntity var1);

    public boolean check(LivingEntity var1, LivingEntity var2);

    public boolean check(LivingEntity var1, Location var2);
}

