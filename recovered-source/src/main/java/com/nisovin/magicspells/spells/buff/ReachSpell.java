/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Effect
 *  org.bukkit.GameMode
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.block.BlockState
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.block.Action
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.spells.buff;

import com.nisovin.magicspells.events.MagicSpellsBlockBreakEvent;
import com.nisovin.magicspells.events.MagicSpellsBlockPlaceEvent;
import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Effect;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class ReachSpell
extends BuffSpell {
    private final Set<UUID> reaching;
    private final int range = this.getConfigInt("range", 15);
    private final boolean dropBlocks = this.getConfigBoolean("drop-blocks", true);
    private final boolean consumeBlocks = this.getConfigBoolean("consume-blocks", true);
    private final Set<Material> disallowedBreakBlocks;
    private final Set<Material> disallowedPlaceBlocks;

    public ReachSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        Material material;
        this.reaching = new HashSet<UUID>();
        this.disallowedPlaceBlocks = new HashSet<Material>();
        this.disallowedBreakBlocks = new HashSet<Material>();
        List<String> list = this.getConfigStringList("disallowed-break-blocks", null);
        if (list != null) {
            for (String s : list) {
                material = Util.getMaterial(s);
                if (material == null) continue;
                this.disallowedBreakBlocks.add(material);
            }
        }
        if ((list = this.getConfigStringList("disallowed-place-blocks", null)) != null) {
            for (String s : list) {
                material = Util.getMaterial(s);
                if (material == null) continue;
                this.disallowedBreakBlocks.add(material);
            }
        }
    }

    @Override
    public boolean castBuff(LivingEntity entity, float power, String[] args2) {
        this.reaching.add(entity.getUniqueId());
        return true;
    }

    @Override
    public boolean isActive(LivingEntity entity) {
        return this.reaching.contains(entity.getUniqueId());
    }

    @Override
    public void turnOffBuff(LivingEntity entity) {
        this.reaching.remove(entity.getUniqueId());
    }

    @Override
    protected void turnOff() {
        this.reaching.clear();
    }

    @EventHandler(priority=EventPriority.HIGHEST)
    public void onPlayerInteract(PlayerInteractEvent event) {
        ItemStack inHand;
        if (!this.isActive((LivingEntity)event.getPlayer())) {
            return;
        }
        Player player = event.getPlayer();
        if (this.isExpired((LivingEntity)player)) {
            this.turnOff((LivingEntity)player);
            return;
        }
        Action action = event.getAction();
        List<Block> targets = this.getLastTwoTargetedBlocks((LivingEntity)player, this.range);
        if (targets == null) {
            return;
        }
        if (targets.size() != 2) {
            return;
        }
        Block airBlock = targets.get(0);
        Block targetBlock = targets.get(1);
        if (!(action != Action.LEFT_CLICK_AIR && action != Action.LEFT_CLICK_BLOCK || BlockUtils.isAir(targetBlock.getType()))) {
            if (this.disallowedBreakBlocks.contains(targetBlock.getType())) {
                return;
            }
            MagicSpellsBlockBreakEvent evt = new MagicSpellsBlockBreakEvent(targetBlock, player);
            EventUtil.call((Event)evt);
            if (evt.isCancelled()) {
                return;
            }
            targetBlock.getWorld().playEffect(targetBlock.getLocation(), Effect.STEP_SOUND, (Object)targetBlock.getType());
            if (this.dropBlocks && player.getGameMode() == GameMode.SURVIVAL) {
                targetBlock.breakNaturally();
            } else {
                targetBlock.setType(Material.AIR);
            }
            this.addUseAndChargeCost((LivingEntity)player);
        } else if ((action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) && !BlockUtils.isAir(targetBlock.getType()) && (inHand = player.getEquipment().getItemInMainHand()) != null && inHand.getType() != Material.AIR && inHand.getType().isBlock()) {
            if (this.disallowedPlaceBlocks.contains(inHand.getType())) {
                return;
            }
            BlockState prevState = airBlock.getState();
            BlockState state = airBlock.getState();
            state.setType(inHand.getType());
            state.setData(inHand.getData());
            state.update(true);
            MagicSpellsBlockPlaceEvent evt = new MagicSpellsBlockPlaceEvent(airBlock, prevState, targetBlock, inHand, player, true);
            EventUtil.call((Event)evt);
            if (evt.isCancelled()) {
                prevState.update(true);
                return;
            }
            if (this.consumeBlocks && player.getGameMode() != GameMode.CREATIVE) {
                if (inHand.getAmount() > 1) {
                    inHand.setAmount(inHand.getAmount() - 1);
                    player.getEquipment().setItemInMainHand(inHand);
                } else {
                    player.getEquipment().setItemInMainHand(null);
                }
                this.addUseAndChargeCost((LivingEntity)player);
                event.setCancelled(true);
            }
        }
    }
}

