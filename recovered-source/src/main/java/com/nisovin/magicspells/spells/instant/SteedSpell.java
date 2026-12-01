/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Material
 *  org.bukkit.entity.AbstractHorse
 *  org.bukkit.entity.AnimalTamer
 *  org.bukkit.entity.ChestedHorse
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.EntityType
 *  org.bukkit.entity.Horse
 *  org.bukkit.entity.Horse$Color
 *  org.bukkit.entity.Horse$Style
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.entity.EntityDamageEvent
 *  org.bukkit.event.entity.PlayerDeathEvent
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.event.inventory.InventoryType
 *  org.bukkit.event.player.PlayerQuitEvent
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.ItemStack
 *  org.spigotmc.event.entity.EntityDismountEvent
 */
package com.nisovin.magicspells.spells.instant;

import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.AbstractHorse;
import org.bukkit.entity.AnimalTamer;
import org.bukkit.entity.ChestedHorse;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Horse;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.spigotmc.event.entity.EntityDismountEvent;

public class SteedSpell
extends InstantSpell {
    private final Map<UUID, Integer> mounted = new HashMap<UUID, Integer>();
    private final Random random = new Random();
    private final boolean gravity = this.getConfigBoolean("gravity", true);
    private final boolean hasChest = this.getConfigBoolean("has-chest", false);
    private final double jumpStrength = this.getConfigDouble("jump-strength", 1.0);
    private final String strAlreadyMounted = this.getConfigString("str-already-mounted", "You are already mounted!");
    private final EntityType type = Util.getEntityType(this.getConfigString("type", "horse"));
    private Horse.Color color;
    private Horse.Style style;
    private ItemStack armor;

    public SteedSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        if (this.type == EntityType.HORSE) {
            MagicItem magicItem;
            String c = this.getConfigString("color", "");
            String s = this.getConfigString("style", "");
            String a = this.getConfigString("armor", "");
            if (!c.isEmpty()) {
                for (Horse.Color color : Horse.Color.values()) {
                    if (!color.name().equalsIgnoreCase(c)) continue;
                    this.color = color;
                    break;
                }
                if (this.color == null) {
                    DebugHandler.debugBadEnumValue(Horse.Color.class, c);
                }
            }
            if (!s.isEmpty()) {
                for (Horse.Color color : Horse.Style.values()) {
                    if (!color.name().equalsIgnoreCase(s)) continue;
                    this.style = color;
                    break;
                }
                if (this.style == null) {
                    DebugHandler.debugBadEnumValue(Horse.Style.class, s);
                }
            }
            if (!a.isEmpty() && (magicItem = MagicItems.getMagicItemFromString(a)) != null) {
                this.armor = magicItem.getItemStack();
            }
        }
    }

    @Override
    public void turnOff() {
        for (UUID id : this.mounted.keySet()) {
            Player player = Bukkit.getPlayer((UUID)id);
            if (player == null || player.getVehicle() == null) continue;
            player.getVehicle().eject();
        }
        this.mounted.clear();
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            if (livingEntity.getVehicle() != null) {
                this.sendMessage(this.strAlreadyMounted, livingEntity, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            Entity entity = livingEntity.getWorld().spawnEntity(livingEntity.getLocation(), this.type);
            entity.setGravity(this.gravity);
            if (entity instanceof AbstractHorse) {
                ((AbstractHorse)entity).setAdult();
                ((AbstractHorse)entity).setTamed(true);
                if (livingEntity instanceof AnimalTamer) {
                    ((AbstractHorse)entity).setOwner((AnimalTamer)livingEntity);
                }
                ((AbstractHorse)entity).setJumpStrength(this.jumpStrength);
                ((AbstractHorse)entity).getInventory().setSaddle(new ItemStack(Material.SADDLE));
                if (entity instanceof Horse) {
                    if (this.color != null) {
                        ((Horse)entity).setColor(this.color);
                    } else {
                        ((Horse)entity).setColor(Horse.Color.values()[this.random.nextInt(Horse.Color.values().length)]);
                    }
                    if (this.style != null) {
                        ((Horse)entity).setStyle(this.style);
                    } else {
                        ((Horse)entity).setStyle(Horse.Style.values()[this.random.nextInt(Horse.Style.values().length)]);
                    }
                    if (this.armor != null) {
                        ((Horse)entity).getInventory().setArmor(this.armor);
                    }
                } else if (entity instanceof ChestedHorse) {
                    ((ChestedHorse)entity).setCarryingChest(this.hasChest);
                }
            }
            entity.addPassenger((Entity)livingEntity);
            this.playSpellEffects(EffectPosition.CASTER, (Entity)livingEntity);
            this.mounted.put(livingEntity.getUniqueId(), entity.getEntityId());
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @EventHandler
    private void onDamage(EntityDamageEvent event) {
        if (this.mounted.containsValue(event.getEntity().getEntityId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
    private void onInventoryInteract(InventoryClickEvent event) {
        Player pl = (Player)event.getWhoClicked();
        Inventory inv = event.getInventory();
        if (inv.getType() != InventoryType.CHEST) {
            return;
        }
        if (!this.mounted.containsKey(pl.getUniqueId())) {
            return;
        }
        event.setCancelled(true);
    }

    @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
    private void onDismount(EntityDismountEvent event) {
        if (!(event.getEntity() instanceof Player)) {
            return;
        }
        Player player = (Player)event.getEntity();
        if (!this.mounted.containsKey(player.getUniqueId())) {
            return;
        }
        this.mounted.remove(player.getUniqueId());
        event.getDismounted().remove();
        this.playSpellEffects(EffectPosition.DISABLED, (Entity)player);
    }

    @EventHandler
    private void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        if (!this.mounted.containsKey(player.getUniqueId())) {
            return;
        }
        if (player.getVehicle() == null) {
            return;
        }
        this.mounted.remove(player.getUniqueId());
        Entity vehicle = player.getVehicle();
        vehicle.eject();
        vehicle.remove();
    }

    @EventHandler
    private void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        if (!this.mounted.containsKey(player.getUniqueId())) {
            return;
        }
        if (player.getVehicle() == null) {
            return;
        }
        this.mounted.remove(player.getUniqueId());
        Entity vehicle = player.getVehicle();
        vehicle.eject();
        vehicle.remove();
    }
}

