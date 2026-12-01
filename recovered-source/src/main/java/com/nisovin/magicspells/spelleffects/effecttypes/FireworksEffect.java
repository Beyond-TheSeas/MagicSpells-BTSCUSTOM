/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Color
 *  org.bukkit.FireworkEffect
 *  org.bukkit.FireworkEffect$Type
 *  org.bukkit.Location
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.Firework
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.entity.EntityDamageByEntityEvent
 *  org.bukkit.inventory.meta.FireworkMeta
 *  org.bukkit.metadata.FixedMetadataValue
 *  org.bukkit.metadata.MetadataValue
 *  org.bukkit.plugin.Plugin
 */
package com.nisovin.magicspells.spelleffects.effecttypes;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.spelleffects.SpellEffect;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Firework;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.plugin.Plugin;

public class FireworksEffect
extends SpellEffect
implements Listener {
    private int type;
    private int flightDuration;
    private boolean trail;
    private boolean flicker;
    private int[] colors = new int[]{0xFF0000};
    private int[] fadeColors = new int[]{0xFF0000};

    @Override
    public void loadFromConfig(ConfigurationSection config) {
        String[] fc;
        this.type = config.getInt("type", 0);
        this.flightDuration = config.getInt("flight", 0);
        this.trail = config.getBoolean("trail", false);
        this.flicker = config.getBoolean("flicker", false);
        String[] c = config.getString("colors", "FF0000").replace(" ", "").split(",");
        if (c.length > 0) {
            this.colors = new int[c.length];
            for (int i = 0; i < this.colors.length; ++i) {
                try {
                    this.colors[i] = Integer.parseInt(c[i], 16);
                    continue;
                }
                catch (NumberFormatException e) {
                    this.colors[i] = 0;
                }
            }
        }
        if ((fc = config.getString("fade-colors", "").replace(" ", "").split(",")).length > 0) {
            this.fadeColors = new int[fc.length];
            for (int i = 0; i < this.fadeColors.length; ++i) {
                try {
                    this.fadeColors[i] = Integer.parseInt(fc[i], 16);
                    continue;
                }
                catch (NumberFormatException e) {
                    this.fadeColors[i] = 0;
                }
            }
        }
        MagicSpells.registerEvents(this);
    }

    @Override
    public Runnable playEffectLocation(Location location) {
        FireworkEffect.Type t = FireworkEffect.Type.BALL;
        if (this.type == 1) {
            t = FireworkEffect.Type.BALL_LARGE;
        } else if (this.type == 2) {
            t = FireworkEffect.Type.STAR;
        } else if (this.type == 3) {
            t = FireworkEffect.Type.CREEPER;
        } else if (this.type == 4) {
            t = FireworkEffect.Type.BURST;
        }
        Color[] c1 = new Color[this.colors.length];
        for (int i = 0; i < this.colors.length; ++i) {
            c1[i] = Color.fromRGB((int)this.colors[i]);
        }
        Color[] c2 = new Color[this.fadeColors.length];
        for (int i = 0; i < this.fadeColors.length; ++i) {
            c2[i] = Color.fromRGB((int)this.fadeColors[i]);
        }
        FireworkEffect effect = FireworkEffect.builder().flicker(this.flicker).trail(this.trail).with(t).withColor(c1).withFade(c2).build();
        Firework firework = (Firework)location.getWorld().spawn(location, Firework.class);
        FireworkMeta meta = firework.getFireworkMeta();
        meta.addEffect(effect);
        meta.setPower(0);
        firework.setFireworkMeta(meta);
        firework.setSilent(true);
        firework.setMetadata("MSFirework", (MetadataValue)new FixedMetadataValue((Plugin)MagicSpells.getInstance(), (Object)"MSFirework"));
        MagicSpells.scheduleDelayedTask(() -> {
            if (!firework.isValid()) {
                return;
            }
            if (firework.isDead()) {
                return;
            }
            firework.detonate();
        }, this.flightDuration);
        return null;
    }

    @EventHandler
    public void onFireworkDamage(EntityDamageByEntityEvent e) {
        Entity damager = e.getDamager();
        if (!damager.hasMetadata("MSFirework")) {
            return;
        }
        e.setCancelled(true);
    }
}

