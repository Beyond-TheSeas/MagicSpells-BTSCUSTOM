/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Effect
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.block.BlockState
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.MagicSpellsBlockPlaceEvent;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.inventory.ItemStack;

public class BuildSpell
extends TargetedSpell
implements TargetedLocationSpell {
    private final Set<Material> allowedTypes;
    private final String strCantBuild = this.getConfigString("str-cant-build", "You can't build there.");
    private final String strInvalidBlock = this.getConfigString("str-invalid-block", "You can't build that block.");
    private final int slot = this.getConfigInt("slot", 0);
    private final boolean consumeBlock = this.getConfigBoolean("consume-block", true);
    private final boolean checkPlugins = this.getConfigBoolean("check-plugins", true);
    private final boolean playBreakEffect = this.getConfigBoolean("show-effect", true);

    public BuildSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        List<String> materials = this.getConfigStringList("allowed-types", null);
        if (materials == null) {
            materials = new ArrayList<String>();
            materials.add("GRASS");
            materials.add("STONE");
            materials.add("DIRT");
        }
        this.allowedTypes = new HashSet<Material>();
        for (String str : materials) {
            Material material = Util.getMaterial(str);
            if (material == null) {
                MagicSpells.error("BuildSpell '" + this.internalName + "' has an invalid material '" + str + "' defined!");
                continue;
            }
            if (!material.isBlock()) {
                MagicSpells.error("BuildSpell '" + this.internalName + "' has a non block material '" + str + "' defined!");
                continue;
            }
            this.allowedTypes.add(material);
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            List<Block> lastBlocks;
            Player player = (Player)livingEntity;
            ItemStack item = player.getInventory().getItem(this.slot);
            if (item == null || !this.isAllowed(item.getType())) {
                return this.noTarget((LivingEntity)player, this.strInvalidBlock);
            }
            try {
                lastBlocks = this.getLastTwoTargetedBlocks((LivingEntity)player, power);
            }
            catch (IllegalStateException e) {
                DebugHandler.debugIllegalState(e);
                lastBlocks = null;
            }
            if (lastBlocks == null || lastBlocks.size() < 2 || BlockUtils.isAir(lastBlocks.get(1).getType())) {
                return this.noTarget((LivingEntity)player, this.strCantBuild);
            }
            boolean built = this.build(player, lastBlocks.get(0), lastBlocks.get(1), item);
            if (!built) {
                return this.noTarget((LivingEntity)player, this.strCantBuild);
            }
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        if (!(caster instanceof Player)) {
            return false;
        }
        ItemStack item = ((Player)caster).getInventory().getItem(this.slot);
        if (item == null || !this.isAllowed(item.getType())) {
            return false;
        }
        Block block = target.getBlock();
        return this.build((Player)caster, block, block, item);
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        return false;
    }

    private boolean isAllowed(Material mat) {
        return mat.isBlock() && this.allowedTypes != null && this.allowedTypes.contains(mat);
    }

    private boolean build(Player player, Block block, Block against, ItemStack item) {
        BlockState previousState = block.getState();
        block.setType(item.getType());
        if (this.checkPlugins) {
            MagicSpellsBlockPlaceEvent event = new MagicSpellsBlockPlaceEvent(block, previousState, against, player.getEquipment().getItemInMainHand(), player, true);
            EventUtil.call((Event)event);
            if (event.isCancelled() && block.getType() == item.getType()) {
                previousState.update(true);
                return false;
            }
        }
        if (this.playBreakEffect) {
            block.getWorld().playEffect(block.getLocation(), Effect.STEP_SOUND, (Object)block.getType());
        }
        this.playSpellEffects((Entity)player, block.getLocation());
        if (this.consumeBlock) {
            int amt = item.getAmount() - 1;
            if (amt > 0) {
                item.setAmount(amt);
                player.getInventory().setItem(this.slot, item);
            } else {
                player.getInventory().setItem(this.slot, null);
            }
        }
        return true;
    }
}

