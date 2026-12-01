/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.block.BlockFace
 *  org.bukkit.block.BlockState
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.MagicSpellsBlockBreakEvent;
import com.nisovin.magicspells.events.MagicSpellsBlockPlaceEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import party.folf.magicspells1_12.CustomMaterial;

public class ReplaceSpell
extends TargetedSpell
implements TargetedLocationSpell {
    private static final List<Location> ongoingBlocks = new ArrayList<Location>();
    private final Map<Block, CustomMaterial> blocks = new HashMap<Block, CustomMaterial>();
    private boolean replaceAll;
    private final List<CustomMaterial> replace = new ArrayList<CustomMaterial>();
    private final List<CustomMaterial> replaceWith = new ArrayList<CustomMaterial>();
    private final List<CustomMaterial> replaceBlacklist = new ArrayList<CustomMaterial>();
    private final int yOffset = this.getConfigInt("y-offset", 0);
    private final int radius;
    private final int radiusUp;
    private final int radiusDown;
    private final int radiusHoriz;
    private int replaceDuration;
    private final boolean circleShape = this.getConfigBoolean("circle-shape", false);
    private final boolean pointBlank;
    private boolean replaceRandom;
    private final boolean powerAffectsRadius;
    private final boolean clientSide;
    private final boolean checkPlugins;

    public ReplaceSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        Material material;
        String[] split_;
        byte data;
        this.radius = this.getConfigInt("radius", 1);
        this.radiusUp = this.getConfigInt("radius-up", 1);
        this.radiusDown = this.getConfigInt("radius-down", 1);
        this.radiusHoriz = this.getConfigInt("radius-horiz", 1);
        this.replaceDuration = this.getConfigInt("duration", 0);
        if (this.replaceDuration < 0) {
            this.replaceDuration = 0;
        }
        this.pointBlank = this.getConfigBoolean("point-blank", false);
        this.replaceRandom = this.getConfigBoolean("replace-random", true);
        this.powerAffectsRadius = this.getConfigBoolean("power-affects-radius", false);
        this.checkPlugins = this.getConfigBoolean("check-plugins", true);
        this.clientSide = this.getConfigBoolean("clientSide", false);
        List<String> list = this.getConfigStringList("replace-blocks", null);
        if (list != null) {
            this.replaceAll = false;
            for (String block : list) {
                if (block.equals("all") || block.equals("any")) {
                    this.replaceAll = true;
                    this.replace.add(new CustomMaterial(Material.AIR));
                    break;
                }
                data = 0;
                if (block.contains(":")) {
                    split_ = block.split(":");
                    block = split_[0];
                    data = Byte.parseByte(split_[1]);
                }
                if ((material = Util.getMaterial(block)) == null) {
                    MagicSpells.error("ReplaceSpell " + this.internalName + " has an invalid replace-blocks item: " + block);
                    continue;
                }
                this.replace.add(new CustomMaterial(material, data));
            }
        }
        if ((list = this.getConfigStringList("replace-with", null)) != null) {
            for (String s : list) {
                data = 0;
                if (s.contains(":")) {
                    split_ = s.split(":");
                    s = split_[0];
                    data = Byte.parseByte(split_[1]);
                }
                if ((material = Util.getMaterial(s)) == null) {
                    MagicSpells.error("ReplaceSpell " + this.internalName + " has an invalid replace-with item: " + s);
                    continue;
                }
                this.replaceWith.add(new CustomMaterial(material, data));
            }
        }
        if ((list = this.getConfigStringList("replace-blacklist", null)) != null) {
            for (String s : list) {
                data = 0;
                if (s.contains(":")) {
                    split_ = s.split(":");
                    s = split_[0];
                    data = Byte.parseByte(split_[1]);
                }
                if ((material = Util.getMaterial(s)) == null) {
                    MagicSpells.error("ReplaceSpell " + this.internalName + " has an invalid replace-blacklist item: " + s);
                    continue;
                }
                this.replaceBlacklist.add(new CustomMaterial(material, data));
            }
        }
        if (!this.replaceRandom && this.replace.size() != this.replaceWith.size()) {
            this.replaceRandom = true;
            MagicSpells.error("ReplaceSpell " + this.internalName + " replace-random false, but replace-blocks and replace-with have different sizes!");
        }
        if (this.replace.isEmpty()) {
            MagicSpells.error("ReplaceSpell " + this.internalName + " has empty replace-blocks list!");
        }
        if (this.replaceWith.isEmpty()) {
            MagicSpells.error("ReplaceSpell " + this.internalName + " has empty replace-with list!");
        }
    }

    @Override
    public void turnOff() {
        if (this.replaceDuration > 0) {
            for (Block b : this.blocks.keySet()) {
                if (!this.clientSide) {
                    b.setType(this.blocks.get(b).getMaterial());
                    b.setData(this.blocks.get(b).getData());
                } else {
                    for (Entity entity : b.getWorld().getNearbyEntities(b.getLocation(), 300.0, 300.0, 300.0)) {
                        if (!(entity instanceof Player)) continue;
                        CustomMaterial mat = this.blocks.get(b);
                        ((Player)entity).sendBlockChange(b.getLocation(), mat.getMaterial(), mat.getData());
                    }
                }
                ongoingBlocks.remove(b.getLocation());
            }
        }
        this.blocks.clear();
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            Block target;
            Block block = target = this.pointBlank ? livingEntity.getLocation().getBlock() : this.getTargetedBlock(livingEntity, power);
            if (target == null) {
                return this.noTarget(livingEntity);
            }
            this.replace(livingEntity, target.getLocation(), power);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        return this.replace(caster, target, power);
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        return this.replace(null, target, power);
    }

    private boolean replace(LivingEntity caster, Location target, float power) {
        boolean replaced = false;
        int d = this.powerAffectsRadius ? Math.round((float)this.radiusDown * power) : this.radiusDown;
        int u = this.powerAffectsRadius ? Math.round((float)this.radiusUp * power) : this.radiusUp;
        int h = this.powerAffectsRadius ? Math.round((float)this.radiusHoriz * power) : this.radiusHoriz;
        Collection players = target.getWorld().getNearbyEntities(target, 300.0, 300.0, 300.0);
        for (int y = target.getBlockY() - d + this.yOffset; y <= target.getBlockY() + u + this.yOffset; ++y) {
            for (int x = target.getBlockX() - h; x <= target.getBlockX() + h; ++x) {
                block2: for (int z = target.getBlockZ() - h; z <= target.getBlockZ() + h; ++z) {
                    Block block = target.getWorld().getBlockAt(x, y, z);
                    if (this.circleShape && block.getLocation().distance(target) >= (double)this.radius) continue;
                    for (int i = 0; i < this.replace.size(); ++i) {
                        if (!this.replaceAll && !this.replace.get(i).equals(new CustomMaterial(block.getType(), block.getData())) || this.replaceAll && this.replaceWith.get(i).equals(new CustomMaterial(block.getType(), block.getData())) || this.replaceBlacklist.contains(new CustomMaterial(block.getType(), block.getData())) || ongoingBlocks.contains(block.getLocation())) continue;
                        this.blocks.put(block, new CustomMaterial(block.getType(), block.getData()));
                        ongoingBlocks.add(block.getLocation());
                        Block finalBlock = block;
                        BlockState previousState = block.getState();
                        if (!this.clientSide) {
                            CustomMaterial mat = this.replaceRandom ? this.replaceWith.get(Util.getRandomInt(this.replaceWith.size())) : this.replaceWith.get(i);
                            block.setType(mat.getMaterial());
                            block.setData(mat.getData());
                        } else {
                            for (Entity nearbyPlayer : players) {
                                if (!(nearbyPlayer instanceof Player)) continue;
                                CustomMaterial mat = this.replaceRandom ? this.replaceWith.get(Util.getRandomInt(this.replaceWith.size())) : this.replaceWith.get(i);
                                ((Player)nearbyPlayer).sendBlockChange(block.getLocation(), mat.getMaterial(), mat.getData());
                            }
                        }
                        if (this.checkPlugins && caster instanceof Player) {
                            Player player = (Player)caster;
                            Block against = target.clone().add(target.getDirection()).getBlock();
                            if (block.equals(against)) {
                                against = block.getRelative(BlockFace.DOWN);
                            }
                            MagicSpellsBlockPlaceEvent event = new MagicSpellsBlockPlaceEvent(block, previousState, against, player.getEquipment().getItemInMainHand(), player, true);
                            EventUtil.call((Event)event);
                            if (event.isCancelled()) {
                                previousState.update(true);
                                return false;
                            }
                        }
                        this.playSpellEffects(EffectPosition.SPECIAL, finalBlock.getLocation());
                        if (this.replaceDuration > 0) {
                            MagicSpells.scheduleDelayedTask(() -> {
                                CustomMaterial previousMat = this.blocks.remove(finalBlock);
                                if (previousMat == null) {
                                    return;
                                }
                                if (this.checkPlugins && caster instanceof Player) {
                                    MagicSpellsBlockBreakEvent event = new MagicSpellsBlockBreakEvent(finalBlock, (Player)caster);
                                    EventUtil.call((Event)event);
                                    if (event.isCancelled()) {
                                        return;
                                    }
                                }
                                if (!this.clientSide) {
                                    finalBlock.setType(previousMat.getMaterial());
                                    finalBlock.setData(previousMat.getData());
                                } else {
                                    for (Entity entity : finalBlock.getWorld().getNearbyEntities(finalBlock.getLocation(), 300.0, 300.0, 300.0)) {
                                        if (!(entity instanceof Player)) continue;
                                        ((Player)entity).sendBlockChange(finalBlock.getLocation(), previousMat.getMaterial(), previousMat.getData());
                                    }
                                }
                                ongoingBlocks.remove(finalBlock.getLocation());
                                this.playSpellEffects(EffectPosition.BLOCK_DESTRUCTION, finalBlock.getLocation());
                            }, this.replaceDuration);
                        }
                        replaced = true;
                        continue block2;
                    }
                }
            }
        }
        if (caster != null) {
            this.playSpellEffects((Entity)caster, target);
        } else {
            this.playSpellEffects(EffectPosition.TARGET, target);
        }
        return replaced;
    }
}

