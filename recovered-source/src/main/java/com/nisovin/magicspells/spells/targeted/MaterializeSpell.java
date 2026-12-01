/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Effect
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.block.BlockFace
 *  org.bukkit.block.BlockState
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 *  org.bukkit.material.MaterialData
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.MagicSpellsBlockBreakEvent;
import com.nisovin.magicspells.events.MagicSpellsBlockPlaceEvent;
import com.nisovin.magicspells.events.SpellTargetLocationEvent;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.material.MaterialData;
import party.folf.magicspells1_12.CustomMaterial;

public class MaterializeSpell
extends TargetedSpell
implements TargetedLocationSpell {
    private static final List<Location> ongoing = new ArrayList<Location>();
    private final List<Block> blocks;
    private final boolean removeBlocks;
    private Set<CustomMaterial> materials;
    private CustomMaterial material;
    private final int resetDelay;
    private final boolean falling;
    private final boolean applyPhysics;
    private final boolean checkPlugins;
    boolean playBreakEffect;
    private final String strFailed;
    private final boolean usePattern;
    private final List<String> patterns;
    private CustomMaterial[][] rowPatterns;
    private final boolean restartPatternEachRow;
    private final boolean randomizePattern;
    private final boolean stretchPattern;
    private final String area;
    private int height;
    private final double fallheight;
    private int rowSize;
    private int columnSize;
    private boolean hasMiddle;
    private final Random rand = new Random();

    public MaterializeSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        String blockType = this.getConfigString("block-type", "stone");
        byte data = 0;
        if (blockType.contains(":")) {
            String[] split_ = blockType.split(":");
            blockType = split_[0];
            data = Byte.parseByte(split_[1]);
        }
        this.material = new CustomMaterial(Util.getMaterial(blockType), data);
        if (this.material.getMaterial() == null || !this.material.getMaterial().isBlock()) {
            MagicSpells.error("MaterializeSpell '" + this.internalName + "' has an invalid block-type defined!");
        }
        this.resetDelay = this.getConfigInt("reset-delay", 0);
        this.falling = this.getConfigBoolean("falling", false);
        this.applyPhysics = this.getConfigBoolean("apply-physics", true);
        this.checkPlugins = this.getConfigBoolean("check-plugins", true);
        this.playBreakEffect = this.getConfigBoolean("play-break-effect", true);
        this.strFailed = this.getConfigString("str-failed", "");
        this.usePattern = this.getConfigBoolean("use-pattern", false);
        this.patterns = this.getConfigStringList("patterns", null);
        this.restartPatternEachRow = this.getConfigBoolean("restart-pattern-each-row", false);
        this.randomizePattern = this.getConfigBoolean("randomize-pattern", false);
        this.stretchPattern = this.getConfigBoolean("stretch-pattern", false);
        this.area = this.getConfigString("area", "1x1");
        this.height = this.getConfigInt("height", 1);
        this.fallheight = this.getConfigDouble("fall-height", 0.5);
        this.removeBlocks = this.getConfigBoolean("remove-blocks", true);
        this.blocks = new ArrayList<Block>();
    }

    @Override
    public void initialize() {
        super.initialize();
        String[] areaparts = this.area.split("x", 2);
        this.rowSize = Integer.parseInt(areaparts[0]);
        this.columnSize = Integer.parseInt(areaparts[1]);
        boolean bl = this.hasMiddle = this.rowSize * this.columnSize % 2 == 1;
        if (!this.hasMiddle && this.patterns != null) {
            MagicSpells.error("MaterializeSpell " + this.internalName + " is using a shape array without a geometrical center! A single block will spawn instead.");
        }
        if (this.height == 0) {
            this.height = 1;
        }
        this.materials = new HashSet<CustomMaterial>();
        boolean ready = this.patterns != null ? this.parseBlocks(this.patterns) : false;
        if (!ready) {
            this.rowPatterns = new CustomMaterial[1][1];
            this.rowPatterns[0][0] = this.material;
            this.materials.add(this.material);
        }
    }

    @Override
    public void turnOff() {
        for (Block b : this.blocks) {
            b.setType(Material.AIR);
            ongoing.remove(b.getLocation());
        }
        this.blocks.clear();
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            List<Block> lastTwo;
            Player player = (Player)livingEntity;
            try {
                lastTwo = this.getLastTwoTargetedBlocks((LivingEntity)player, power);
            }
            catch (IllegalStateException e) {
                DebugHandler.debugIllegalState(e);
                lastTwo = null;
            }
            if (lastTwo == null || lastTwo.size() != 2) {
                return this.noTarget((LivingEntity)player);
            }
            if (!BlockUtils.isAir(lastTwo.get(0).getType()) || BlockUtils.isAir(lastTwo.get(1).getType())) {
                return this.noTarget((LivingEntity)player);
            }
            Block block = lastTwo.get(0);
            Block against = lastTwo.get(1);
            SpellTargetLocationEvent event = new SpellTargetLocationEvent(this, (LivingEntity)player, block.getLocation(), power);
            EventUtil.call(event);
            if (event.isCancelled()) {
                return this.noTarget((LivingEntity)player, this.strFailed);
            }
            block = event.getTargetLocation().getBlock();
            if (!this.hasMiddle) {
                boolean done = this.materialize(player, block, against);
                if (!done) {
                    return this.noTarget((LivingEntity)player, this.strFailed);
                }
                return Spell.PostCastAction.HANDLE_NORMALLY;
            }
            Location patternStart = against.getLocation();
            patternStart.setX((double)against.getX() - Math.ceil(this.rowSize / 2));
            patternStart.setZ((double)against.getZ() - Math.ceil(this.columnSize / 2));
            Location spawnBlock = patternStart;
            int rowPosition = 0;
            for (int y = 0; y < this.height; ++y) {
                int patternPosition = 0;
                for (int z = 0; z < this.columnSize; ++z) {
                    spawnBlock = patternStart.clone().add(0.0, (double)y, (double)z);
                    if (this.patterns != null && patternPosition >= this.patterns.size()) {
                        patternPosition = 0;
                    }
                    int rowLength = this.getRowLength(patternPosition);
                    if (this.restartPatternEachRow) {
                        rowPosition = 0;
                    }
                    for (int x = 0; x < this.rowSize; ++x) {
                        Block ground = spawnBlock.getBlock();
                        Block air = ground.getRelative(BlockFace.UP);
                        if (rowPosition >= rowLength) {
                            rowPosition = 0;
                        }
                        this.material = !this.stretchPattern || y < 1 ? this.blockGenerator(this.randomizePattern, patternPosition, rowPosition) : new CustomMaterial(ground.getType(), ground.getData());
                        ++rowPosition;
                        boolean done = this.materialize(player, air, ground);
                        if (!done) {
                            return this.noTarget((LivingEntity)player, this.strFailed);
                        }
                        spawnBlock.setX((double)(ground.getX() + 1));
                    }
                    ++patternPosition;
                }
            }
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        Block against;
        if (!(caster instanceof Player)) {
            return false;
        }
        Block block = target.getBlock();
        if (block.equals(against = target.clone().add(target.getDirection()).getBlock())) {
            against = block.getRelative(BlockFace.DOWN);
        }
        if (block.getType() == Material.AIR) {
            return this.materialize((Player)caster, block, against);
        }
        Block block2 = block.getRelative(BlockFace.UP);
        if (block2.getType() == Material.AIR) {
            return this.materialize(null, block2, block);
        }
        return false;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        Block block = target.getBlock();
        if (block.getType() == Material.AIR) {
            return this.materialize(null, block, block);
        }
        Block block2 = block.getRelative(BlockFace.UP);
        if (block2.getType() == Material.AIR) {
            return this.materialize(null, block2, block);
        }
        return false;
    }

    private int getRowLength(int patternPosition) {
        return this.rowPatterns[patternPosition].length;
    }

    private boolean parseBlocks(List<String> patternList) {
        if (patternList == null) {
            return false;
        }
        int patternSize = patternList.size();
        int iteration = 0;
        this.rowPatterns = new CustomMaterial[patternSize][];
        for (String list : patternList) {
            String[] split = list.split(",");
            int arraySize = split.length;
            int blockPosition = 0;
            this.rowPatterns[iteration] = new CustomMaterial[arraySize];
            for (String block : split) {
                Material mat;
                byte data = 0;
                if (block.contains(":")) {
                    String[] split_ = block.split(":");
                    block = split[0];
                    data = Byte.parseByte(split[1]);
                }
                if ((mat = Util.getMaterial(block)) == null) {
                    mat = Material.STONE;
                }
                CustomMaterial cmat = new CustomMaterial(mat, data);
                this.materials.add(cmat);
                this.rowPatterns[iteration][blockPosition] = cmat;
                ++blockPosition;
            }
            ++iteration;
        }
        return true;
    }

    private CustomMaterial blockGenerator(boolean randomize, int patternPosition, int rowPosition) {
        int randomIndex = this.rand.nextInt(this.getRowLength(patternPosition));
        CustomMaterial mat = !randomize ? this.rowPatterns[patternPosition][rowPosition] : this.rowPatterns[patternPosition][randomIndex];
        return mat;
    }

    private boolean materialize(Player player, Block block, Block against) {
        if (ongoing.contains(block.getLocation())) {
            return false;
        }
        BlockState blockState = block.getState();
        if (this.checkPlugins && player != null) {
            block.setType(this.material.getMaterial(), false);
            block.setData(this.material.getData(), false);
            MagicSpellsBlockPlaceEvent event = new MagicSpellsBlockPlaceEvent(block, blockState, against, player.getEquipment().getItemInMainHand(), player, true);
            EventUtil.call((Event)event);
            blockState.update(true);
            if (event.isCancelled()) {
                return false;
            }
        }
        if (!this.falling) {
            block.setType(this.material.getMaterial(), this.applyPhysics);
            block.setData(this.material.getData(), this.applyPhysics);
        } else {
            block.getLocation().getWorld().spawnFallingBlock(block.getLocation().add(0.5, this.fallheight, 0.5), new MaterialData(this.material.getMaterial(), this.material.getData()));
        }
        if (player != null) {
            this.playSpellEffects(EffectPosition.CASTER, (Entity)player);
            this.playSpellEffects(EffectPosition.TARGET, block.getLocation());
            this.playSpellEffectsTrail(player.getLocation(), block.getLocation());
        }
        if (this.playBreakEffect) {
            block.getWorld().playEffect(block.getLocation(), Effect.STEP_SOUND, (Object)block.getType());
        }
        if (this.removeBlocks) {
            this.blocks.add(block);
        }
        if (this.resetDelay > 0 && !this.falling) {
            MagicSpells.scheduleDelayedTask(() -> {
                if (this.materials.contains(new CustomMaterial(block.getType(), block.getData())) || block.getType().equals((Object)Material.STATIONARY_WATER) && this.materials.contains(new CustomMaterial(Material.WATER, block.getData())) || block.getType().equals((Object)Material.STATIONARY_LAVA) && this.materials.contains(new CustomMaterial(Material.LAVA, block.getData()))) {
                    this.blocks.remove(block);
                    ongoing.remove(block.getLocation());
                    this.playSpellEffects(EffectPosition.DELAYED, block.getLocation());
                    if (this.checkPlugins && player != null) {
                        MagicSpellsBlockBreakEvent event = new MagicSpellsBlockBreakEvent(block, player);
                        EventUtil.call((Event)event);
                        if (event.isCancelled()) {
                            return;
                        }
                    }
                    block.setType(Material.AIR);
                    this.playSpellEffects(EffectPosition.BLOCK_DESTRUCTION, block.getLocation());
                    if (this.playBreakEffect) {
                        block.getWorld().playEffect(block.getLocation(), Effect.STEP_SOUND, (Object)block.getType());
                    }
                }
            }, this.resetDelay);
        }
        return true;
    }
}

