/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.Entity
 */
package com.nisovin.magicspells.spelleffects.effecttypes;

import com.nisovin.magicspells.shaded.effectlib.util.DynamicLocation;
import com.nisovin.magicspells.spelleffects.effecttypes.EffectLibEffect;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;

public class EffectLibLineEffect
extends EffectLibEffect {
    private boolean forceStaticOriginLocation;
    private boolean forceStaticTargetLocation;

    @Override
    public void loadFromConfig(ConfigurationSection section) {
        super.loadFromConfig(section);
        this.forceStaticOriginLocation = section.getBoolean("static-origin-location", true);
        this.forceStaticTargetLocation = section.getBoolean("static-target-location", false);
    }

    @Override
    public Runnable playEffect(Location location1, Location location2) {
        this.updateManager();
        this.manager.start(this.className, this.effectLibSection, new DynamicLocation(location1), new DynamicLocation(location2), (ConfigurationSection)null, null);
        return null;
    }

    @Override
    public void playTrackingLinePatterns(Location origin, Location target, Entity originEntity, Entity targetEntity) {
        this.updateManager();
        if (this.forceStaticOriginLocation) {
            if (origin == null && originEntity != null) {
                origin = originEntity.getLocation();
            }
            originEntity = null;
        }
        if (this.forceStaticTargetLocation) {
            if (target == null && targetEntity != null) {
                target = targetEntity.getLocation();
            }
            targetEntity = null;
        }
        this.manager.start(this.className, this.effectLibSection, new DynamicLocation(origin, originEntity), new DynamicLocation(target, targetEntity), (ConfigurationSection)null, null);
    }
}

