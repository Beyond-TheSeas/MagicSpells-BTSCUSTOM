/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Color
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.Particle
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 */
package catt.snoop.magicspell112.events;

import com.nisovin.magicspells.shaded.effectlib.EffectManager;
import com.nisovin.magicspells.shaded.effectlib.util.ParticleOptions;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public abstract class ParticleDisplay {
    private EffectManager manager;

    public abstract void display(Particle var1, Location var2, float var3, float var4, float var5, float var6, int var7, float var8, Color var9, Material var10, byte var11, double var12, List<Player> var14);

    protected void display(Particle particle, Location center, float offsetX, float offsetY, float offsetZ, float speed, int amount, Object data, double range, List<Player> targetPlayers) {
        block6: {
            try {
                if (targetPlayers == null) {
                    double squared = range * range;
                    for (Player player : Bukkit.getOnlinePlayers()) {
                        if (player.getWorld() != center.getWorld() || player.getLocation().distanceSquared(center) > squared) continue;
                        player.spawnParticle(particle, center, amount, (double)offsetX, (double)offsetY, (double)offsetZ, (double)speed, data);
                    }
                } else {
                    for (Player player : targetPlayers) {
                        player.spawnParticle(particle, center, amount, (double)offsetX, (double)offsetY, (double)offsetZ, (double)speed, data);
                    }
                }
            }
            catch (Exception ex) {
                if (this.manager == null) break block6;
                this.manager.onError(ex);
            }
        }
    }

    protected void displayItem(Particle particle, Location center, float offsetX, float offsetY, float offsetZ, float speed, int amount, Material material, byte materialData, double range, List<Player> targetPlayers) {
        if (material == null || material == Material.AIR) {
            return;
        }
        ItemStack item = new ItemStack(material);
        item.setDurability((short)materialData);
        this.display(particle, center, offsetX, offsetY, offsetZ, speed, amount, item, range, targetPlayers);
    }

    protected void displayLegacyColored(Particle particle, Location center, float speed, Color color, double range, List<Player> targetPlayers) {
        int amount = 0;
        if (speed == 0.0f) {
            speed = 1.0f;
        }
        float offsetX = (float)color.getRed() / 255.0f;
        float offsetY = (float)color.getGreen() / 255.0f;
        float offsetZ = (float)color.getBlue() / 255.0f;
        if (offsetX < Float.MIN_NORMAL) {
            offsetX = Float.MIN_NORMAL;
        }
        this.display(particle, center, offsetX, offsetY, offsetZ, speed, amount, null, range, targetPlayers);
    }

    public void setManager(EffectManager manager) {
        this.manager = manager;
    }

    public static ParticleDisplay newInstance() {
        ParticleDisplay display;
        try {
            Particle.valueOf((String)"SQUID_INK");
            display = new ParticleDisplay(){

                @Override
                public void display(Particle particle, Location center, float offsetX, float offsetY, float offsetZ, float speed, int amount, float size, Color color, Material material, byte materialData, double range, List<Player> targetPlayers) {
                }

                @Override
                public void display(Particle particle, ParticleOptions options, Location center, double range, List<Player> targetPlayers) {
                }
            };
        }
        catch (Throwable not13) {
            display = new ParticleDisplay(){

                @Override
                public void display(Particle particle, Location center, float offsetX, float offsetY, float offsetZ, float speed, int amount, float size, Color color, Material material, byte materialData, double range, List<Player> targetPlayers) {
                }

                @Override
                public void display(Particle particle, ParticleOptions options, Location center, double range, List<Player> targetPlayers) {
                }
            };
        }
        return display;
    }

    public abstract void display(Particle var1, ParticleOptions var2, Location var3, double var4, List<Player> var6);
}

