/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Color
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.Particle
 *  org.bukkit.entity.Player
 *  org.bukkit.material.MaterialData
 */
package com.nisovin.magicspells.shaded.effectlib.util.versions;

import com.nisovin.magicspells.shaded.effectlib.util.ParticleDisplay;
import com.nisovin.magicspells.shaded.effectlib.util.ParticleOptions;
import com.nisovin.magicspells.spelleffects.effecttypes.BtsVisualSender;
import java.util.List;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.material.MaterialData;

public class ParticleDisplay_12
extends ParticleDisplay {
    @Override
    public void display(Particle particle, ParticleOptions options, Location center, double range, List<Player> targetPlayers) {
        Color color = options.color;
        if (color != null && particle == Particle.REDSTONE) {
            BtsVisualSender.sendDust(center, options.amount, options.offsetX, options.offsetY, options.offsetZ,
                    color, options.toColor, options.size, options.speed, targetPlayers == null ? players(center, range) : targetPlayers,
                    options.toColor != null);
            return;
        }
        if (color != null && (particle == Particle.SPELL_MOB || particle == Particle.SPELL_MOB_AMBIENT)) {
            this.displayLegacyColored(particle, options, center, range, targetPlayers);
            return;
        }
        if (particle == Particle.ITEM_CRACK) {
            this.displayItem(particle, options, center, range, targetPlayers);
            return;
        }
        if (particle == Particle.BLOCK_CRACK || particle == Particle.BLOCK_DUST || particle.name().equals("FALLING_DUST")) {
            Material material = options.material;
            if (material == null || material.name().contains("AIR")) {
                return;
            }
            options.data = new MaterialData(material, options.materialData);
        }
        this.spawnParticle(particle, options, center, range, targetPlayers);
    }

    private List<Player> players(Location center, double range) {
        List<Player> players = new java.util.ArrayList<Player>();
        double squared = range * range;
        for (Player player : center.getWorld().getPlayers()) if (player.getLocation().distanceSquared(center) <= squared) players.add(player);
        return players;
    }
}
