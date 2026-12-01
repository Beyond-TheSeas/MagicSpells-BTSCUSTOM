/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.World
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.EntityType
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.instant;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.PlayerNameUtils;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import java.util.List;
import java.util.TreeSet;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public class DowseSpell
extends InstantSpell {
    private Material material;
    private EntityType entityType;
    private String playerName;
    private final String strNotFound;
    private int radius;
    private final boolean setCompass;
    private final boolean getDistance;
    private final boolean rotatePlayer;

    public DowseSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        String blockName = this.getConfigString("block-type", "");
        String entityName = this.getConfigString("entity-type", "");
        if (!blockName.isEmpty()) {
            this.material = Util.getMaterial(blockName);
        }
        if (!entityName.isEmpty()) {
            if (entityName.equalsIgnoreCase("player")) {
                this.entityType = EntityType.PLAYER;
            } else if (entityName.toLowerCase().startsWith("player:")) {
                this.entityType = EntityType.PLAYER;
                this.playerName = entityName.split(":")[1];
            } else {
                this.entityType = Util.getEntityType(entityName);
            }
        }
        this.strNotFound = this.getConfigString("str-not-found", "No dowsing target found.");
        this.radius = this.getConfigInt("radius", 4);
        this.setCompass = this.getConfigBoolean("set-compass", true);
        this.rotatePlayer = this.getConfigBoolean("rotate-player", true);
        boolean bl = this.getDistance = this.strCastSelf != null && this.strCastSelf.contains("%d");
        if (this.material == null && this.entityType == null) {
            MagicSpells.error("DowseSpell '" + this.internalName + "' has no dowse target (block or entity) defined!");
        }
        if (this.radius > MagicSpells.getGlobalRadius()) {
            this.radius = MagicSpells.getGlobalRadius();
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        block17: {
            int distance;
            Player player;
            block19: {
                Player foundEntity;
                block21: {
                    double distanceSq;
                    block20: {
                        block22: {
                            block18: {
                                if (state != Spell.SpellCastState.NORMAL || !(livingEntity instanceof Player)) break block17;
                                player = (Player)livingEntity;
                                distance = -1;
                                if (this.material == null) break block18;
                                Block foundBlock = null;
                                Location loc = player.getLocation();
                                World world = player.getWorld();
                                int cx = loc.getBlockX();
                                int cy = loc.getBlockY();
                                int cz = loc.getBlockZ();
                                block0: for (int r = 1; r <= Math.round((float)this.radius * power); ++r) {
                                    for (int x = -r; x <= r; ++x) {
                                        for (int y = -r; y <= r; ++y) {
                                            for (int z = -r; z <= r; ++z) {
                                                Block block;
                                                if (x != r && y != r && z != r && -x != r && -y != r && -z != r || !this.material.equals((Object)(block = world.getBlockAt(cx + x, cy + y, cz + z)).getType())) continue;
                                                foundBlock = block;
                                                break block0;
                                            }
                                        }
                                    }
                                }
                                if (foundBlock == null) {
                                    this.sendMessage(this.strNotFound, (LivingEntity)player, args2);
                                    return Spell.PostCastAction.ALREADY_HANDLED;
                                }
                                if (this.rotatePlayer) {
                                    Vector v = foundBlock.getLocation().add(0.5, 0.5, 0.5).subtract(player.getEyeLocation()).toVector().normalize();
                                    Util.setFacing(player, v);
                                }
                                if (this.setCompass) {
                                    player.setCompassTarget(foundBlock.getLocation());
                                }
                                if (this.getDistance) {
                                    distance = (int)Math.round(player.getLocation().distance(foundBlock.getLocation()));
                                }
                                break block19;
                            }
                            if (this.entityType == null) break block19;
                            foundEntity = null;
                            distanceSq = this.radius * this.radius;
                            if (this.entityType != EntityType.PLAYER || this.playerName == null) break block20;
                            foundEntity = PlayerNameUtils.getPlayerExact(this.playerName);
                            if (foundEntity == null) break block21;
                            if (foundEntity.getWorld().equals(player.getWorld())) break block22;
                            foundEntity = null;
                            break block21;
                        }
                        if (this.radius <= 0 || !(player.getLocation().distanceSquared(foundEntity.getLocation()) > distanceSq)) break block21;
                        foundEntity = null;
                        break block21;
                    }
                    List nearby = player.getNearbyEntities((double)this.radius, (double)this.radius, (double)this.radius);
                    Location playerLoc = player.getLocation();
                    TreeSet<NearbyEntity> ordered = new TreeSet<NearbyEntity>();
                    for (Entity e : nearby) {
                        double d;
                        if (e.getType() != this.entityType || !((d = e.getLocation().distanceSquared(playerLoc)) < distanceSq)) continue;
                        ordered.add(new NearbyEntity(e, d));
                    }
                    if (!ordered.isEmpty()) {
                        for (NearbyEntity ne : ordered) {
                            if (ne.entity instanceof LivingEntity) {
                                SpellTargetEvent event = new SpellTargetEvent(this, (LivingEntity)player, (LivingEntity)ne.entity, power);
                                EventUtil.call(event);
                                if (event.isCancelled()) continue;
                                foundEntity = ne.entity;
                                break;
                            }
                            foundEntity = ne.entity;
                            break;
                        }
                    }
                }
                if (foundEntity == null) {
                    this.sendMessage(this.strNotFound, (LivingEntity)player, args2);
                    return Spell.PostCastAction.ALREADY_HANDLED;
                }
                if (this.rotatePlayer) {
                    Location l = foundEntity instanceof LivingEntity ? ((LivingEntity)foundEntity).getEyeLocation() : foundEntity.getLocation();
                    Vector v = l.subtract(player.getEyeLocation()).toVector().normalize();
                    Util.setFacing(player, v);
                }
                if (this.setCompass) {
                    player.setCompassTarget(foundEntity.getLocation());
                }
                if (this.getDistance) {
                    distance = (int)Math.round(player.getLocation().distance(foundEntity.getLocation()));
                }
            }
            this.playSpellEffects(EffectPosition.CASTER, (Entity)player);
            if (this.getDistance) {
                this.sendMessage(this.strCastSelf, (LivingEntity)player, args2, "%d", distance + "");
                this.sendMessageNear((LivingEntity)player, this.strCastOthers);
                return Spell.PostCastAction.NO_MESSAGES;
            }
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    private static class NearbyEntity
    implements Comparable<NearbyEntity> {
        private final Entity entity;
        private final double distanceSquared;

        private NearbyEntity(Entity entity, double distanceSquared) {
            this.entity = entity;
            this.distanceSquared = distanceSquared;
        }

        @Override
        public int compareTo(NearbyEntity e) {
            if (e.distanceSquared < this.distanceSquared) {
                return -1;
            }
            if (e.distanceSquared > this.distanceSquared) {
                return 1;
            }
            return 0;
        }
    }
}

