/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.block.Action
 *  org.bukkit.event.entity.EntityShootBowEvent
 *  org.bukkit.event.player.PlayerAnimationEvent
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.event.player.PlayerItemHeldEvent
 *  org.bukkit.inventory.EquipmentSlot
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.metadata.FixedMetadataValue
 *  org.bukkit.metadata.MetadataValue
 *  org.bukkit.plugin.Plugin
 */
package com.nisovin.magicspells.listeners;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Spellbook;
import com.nisovin.magicspells.util.BlockUtils;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.plugin.Plugin;

public class CastListener
implements Listener {
    private final MagicSpells plugin;
    private final Map<String, Long> noCastUntil;

    public CastListener(MagicSpells plugin) {
        this.plugin = plugin;
        this.noCastUntil = new HashMap<String, Long>();
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        boolean noInteract = false;
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            Material m = event.getClickedBlock().getType();
            if (BlockUtils.isWoodDoor(m) || BlockUtils.isWoodTrapdoor(m) || BlockUtils.isWoodButton(m) || BlockUtils.isBed(m) || m == Material.WORKBENCH || m == Material.CHEST || m == Material.TRAPPED_CHEST || m == Material.ENDER_CHEST || m == Material.FURNACE || m == Material.HOPPER || m == Material.LEVER || m == Material.STONE_BUTTON || m == Material.ENCHANTMENT_TABLE) {
                noInteract = true;
            } else if (event.hasItem() && event.getItem().getType().isBlock()) {
                noInteract = true;
            }
            if (m == Material.ENCHANTMENT_TABLE) {
                MagicSpells.getExpBarManager().update(player, player.getLevel(), player.getExp());
            }
        }
        if (noInteract) {
            this.noCastUntil.put(event.getPlayer().getName(), System.currentTimeMillis() + 150L);
            return;
        }
        if (this.isEventCastAction(event)) {
            if (!MagicSpells.isCastingOnAnimate()) {
                this.castSpell(event.getPlayer());
            }
            return;
        }
        if (this.isEventCycleAction(event) && (MagicSpells.isCyclingSpellsOnOffhandAction() || event.getHand() == EquipmentSlot.HAND)) {
            ItemStack inHand = player.getEquipment().getItemInMainHand();
            if (inHand != null && this.isBow(inHand.getType()) && !MagicSpells.canBowCycleSpellsSneaking() && player.isSneaking()) {
                return;
            }
            if (inHand != null && !BlockUtils.isAir(inHand.getType()) || MagicSpells.canCastWithFist()) {
                Spell spell = !player.isSneaking() ? MagicSpells.getSpellbook(player).nextSpell(inHand) : MagicSpells.getSpellbook(player).prevSpell(inHand);
                if (spell == null) {
                    return;
                }
                MagicSpells.sendMessageAndFormat(player, MagicSpells.getStrSpellUsage(), "%s", spell.getName());
                if (MagicSpells.getSpellIconSlot() >= 0) {
                    this.showIcon(player, MagicSpells.getSpellIconSlot(), spell.getSpellIcon());
                }
            }
        }
    }

    @EventHandler
    public void onItemHeldChange(PlayerItemHeldEvent event) {
        if (MagicSpells.getSpellIconSlot() >= 0 && MagicSpells.getSpellIconSlot() <= 8) {
            Player player = event.getPlayer();
            if (event.getNewSlot() == MagicSpells.getSpellIconSlot()) {
                this.showIcon(player, MagicSpells.getSpellIconSlot(), null);
                return;
            }
            Spellbook spellbook = MagicSpells.getSpellbook(player);
            Spell spell = spellbook.getActiveSpell(player.getInventory().getItem(event.getNewSlot()));
            if (spell != null) {
                this.showIcon(player, MagicSpells.getSpellIconSlot(), spell.getSpellIcon());
            } else {
                this.showIcon(player, MagicSpells.getSpellIconSlot(), null);
            }
        }
    }

    @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
    public void onPlayerAnimation(PlayerAnimationEvent event) {
        if (MagicSpells.isCastingOnAnimate()) {
            this.castSpell(event.getPlayer());
        }
    }

    @EventHandler
    public void onPlayerShootBow(EntityShootBowEvent event) {
        if (!(event.getEntity() instanceof Player)) {
            return;
        }
        Player player = (Player)event.getEntity();
        this.castSpell(player);
        event.getProjectile().setMetadata("bow-draw-strength", (MetadataValue)new FixedMetadataValue((Plugin)this.plugin, (Object)Float.valueOf(event.getForce())));
    }

    private void castSpell(Player player) {
        ItemStack inHand = player.getEquipment().getItemInMainHand();
        if (!MagicSpells.canCastWithFist() && (inHand == null || BlockUtils.isAir(inHand.getType()))) {
            return;
        }
        Spellbook spellbook = MagicSpells.getSpellbook(player);
        if (spellbook == null) {
            return;
        }
        Spell spell = spellbook.getActiveSpell(inHand);
        if (spell == null) {
            return;
        }
        if (!spell.canCastWithItem()) {
            return;
        }
        if (MagicSpells.getGlobalCooldown() > 0 && spell.isIgnoringGlobalCooldown()) {
            if (this.noCastUntil.containsKey(player.getName()) && this.noCastUntil.get(player.getName()) > System.currentTimeMillis()) {
                return;
            }
            this.noCastUntil.put(player.getName(), System.currentTimeMillis() + (long)MagicSpells.getGlobalCooldown());
        }
        spell.cast((LivingEntity)player);
    }

    private void showIcon(Player player, int slot, ItemStack icon) {
        if (icon == null) {
            icon = player.getInventory().getItem(MagicSpells.getSpellIconSlot());
        }
        MagicSpells.getVolatileCodeHandler().sendFakeSlotUpdate(player, slot, icon);
    }

    private boolean isBow(Material material) {
        if (material == null) {
            return false;
        }
        return material.name().equalsIgnoreCase("BOW") || material.name().equalsIgnoreCase("CROSSBOW");
    }

    private boolean isEventCastAction(PlayerInteractEvent event) {
        if (MagicSpells.areBowCycleButtonsReversed() && event.hasItem() && this.isBow(event.getItem().getType())) {
            return false;
        }
        return event.getAction() == Action.LEFT_CLICK_AIR || event.getAction() == Action.LEFT_CLICK_BLOCK;
    }

    private boolean isEventCycleAction(PlayerInteractEvent event) {
        if (MagicSpells.areBowCycleButtonsReversed() && event.hasItem() && this.isBow(event.getItem().getType())) {
            return event.getAction() == Action.LEFT_CLICK_AIR || event.getAction() == Action.LEFT_CLICK_BLOCK;
        }
        return event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK;
    }
}

