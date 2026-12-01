/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.HumanEntity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.entity.EntityDamageEvent
 *  org.bukkit.event.entity.EntityDeathEvent
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.event.inventory.InventoryType$SlotType
 *  org.bukkit.event.player.PlayerJoinEvent
 *  org.bukkit.event.player.PlayerQuitEvent
 *  org.bukkit.event.player.PlayerRespawnEvent
 *  org.bukkit.inventory.EntityEquipment
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.plugin.Plugin
 */
package com.nisovin.magicspells.spells.buff;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

public class ArmorSpell
extends BuffSpell {
    private final Set<UUID> armored;
    private final boolean permanent;
    private final boolean replace;
    private final ItemStack helmet;
    private final ItemStack chestplate;
    private final ItemStack leggings;
    private final ItemStack boots;
    private final String strHasArmor;
    private final String hiddenLore = ArmorSpell.getInvisibleLore("MSArmorItem");

    public ArmorSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.permanent = this.getConfigBoolean("permanent", false);
        this.replace = this.getConfigBoolean("replace", false);
        this.helmet = this.getItem(this.getConfigString("helmet", ""));
        this.chestplate = this.getItem(this.getConfigString("chestplate", ""));
        this.leggings = this.getItem(this.getConfigString("leggings", ""));
        this.boots = this.getItem(this.getConfigString("boots", ""));
        this.strHasArmor = this.getConfigString("str-has-armor", "You cannot cast this spell if you are wearing armor.");
        this.armored = new HashSet<UUID>();
    }

    @Override
    public void initialize() {
        super.initialize();
        if (!this.permanent) {
            this.registerEvents(new ArmorListener());
        }
    }

    public static String getInvisibleLore(String s) {
        String lore = "";
        for (char c : s.toCharArray()) {
            lore = lore + "\u00a7" + c;
        }
        return lore;
    }

    private ItemStack getItem(String s) {
        if (s.isEmpty()) {
            return null;
        }
        MagicItem magicItem = MagicItems.getMagicItemFromString(s);
        if (magicItem == null) {
            return null;
        }
        ItemStack item = magicItem.getItemStack();
        if (item == null) {
            if (DebugHandler.isNullCheckEnabled()) {
                NullPointerException e = new NullPointerException("ItemStack is null");
                e.fillInStackTrace();
                DebugHandler.nullCheck(e);
            }
            return null;
        }
        item.setAmount(1);
        if (!this.permanent) {
            ItemMeta meta = item.getItemMeta();
            ArrayList<String> lore = meta.hasLore() ? meta.getLore() : new ArrayList<String>();
            lore.add(this.hiddenLore);
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    @Override
    public boolean castBuff(LivingEntity entity, float power, String[] args2) {
        EntityEquipment inv = entity.getEquipment();
        if (!this.replace && (this.helmet != null && inv.getHelmet() != null || this.chestplate != null && inv.getChestplate() != null || this.leggings != null && inv.getLeggings() != null || this.boots != null && inv.getBoots() != null)) {
            if (entity instanceof Player) {
                this.sendMessage(this.strHasArmor, entity, args2);
            }
            return false;
        }
        this.setArmor(inv);
        if (!this.permanent) {
            this.armored.add(entity.getUniqueId());
        }
        return true;
    }

    @Override
    public boolean recastBuff(LivingEntity entity, float power, String[] args2) {
        return this.castBuff(entity, power, args2);
    }

    @Override
    public boolean isActive(LivingEntity entity) {
        return this.armored.contains(entity.getUniqueId());
    }

    @Override
    public void turnOffBuff(LivingEntity entity) {
        if (!this.armored.remove(entity.getUniqueId())) {
            return;
        }
        if (!entity.isValid()) {
            return;
        }
        EntityEquipment inv = entity.getEquipment();
        this.removeArmor(inv);
    }

    @Override
    protected void turnOff() {
        for (UUID id : this.armored) {
            Entity entity = Bukkit.getEntity((UUID)id);
            if (entity == null || !entity.isValid()) continue;
            EntityEquipment inv = ((LivingEntity)entity).getEquipment();
            this.removeArmor(inv);
        }
        this.armored.clear();
    }

    private void setArmor(EntityEquipment inv) {
        if (this.helmet != null) {
            if (this.replace) {
                inv.setHelmet(null);
            }
            inv.setHelmet(this.helmet.clone());
        }
        if (this.chestplate != null) {
            if (this.replace) {
                inv.setChestplate(null);
            }
            inv.setChestplate(this.chestplate.clone());
        }
        if (this.leggings != null) {
            if (this.replace) {
                inv.setLeggings(null);
            }
            inv.setLeggings(this.leggings.clone());
        }
        if (this.boots != null) {
            if (this.replace) {
                inv.setBoots(null);
            }
            inv.setBoots(this.boots.clone());
        }
    }

    private void removeArmor(EntityEquipment inv) {
        ItemStack invHelmet = inv.getHelmet();
        if (this.helmet != null && invHelmet != null && invHelmet.getType() == this.helmet.getType()) {
            inv.setHelmet(null);
        }
        ItemStack invChestplate = inv.getChestplate();
        if (this.chestplate != null && invChestplate != null && invChestplate.getType() == this.chestplate.getType()) {
            inv.setChestplate(null);
        }
        ItemStack invLeggings = inv.getLeggings();
        if (this.leggings != null && invLeggings != null && invLeggings.getType() == this.leggings.getType()) {
            inv.setLeggings(null);
        }
        ItemStack invBoots = inv.getBoots();
        if (this.boots != null && invBoots != null && invBoots.getType() == this.boots.getType()) {
            inv.setBoots(null);
        }
    }

    private class ArmorListener
    implements Listener {
        private ArmorListener() {
        }

        @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
        public void onEntityDamage(EntityDamageEvent event) {
            Entity entity = event.getEntity();
            if (!(entity instanceof LivingEntity)) {
                return;
            }
            LivingEntity livingEntity = (LivingEntity)entity;
            if (!ArmorSpell.this.isActive(livingEntity)) {
                return;
            }
            if (livingEntity.getNoDamageTicks() >= 10) {
                return;
            }
            ArmorSpell.this.addUseAndChargeCost(livingEntity);
        }

        @EventHandler(priority=EventPriority.MONITOR)
        public void onInventoryClick(InventoryClickEvent event) {
            if (event.getSlotType() != InventoryType.SlotType.ARMOR) {
                return;
            }
            HumanEntity entity = event.getWhoClicked();
            if (!(entity instanceof Player)) {
                return;
            }
            Player p = (Player)entity;
            if (!ArmorSpell.this.isActive((LivingEntity)p)) {
                return;
            }
            event.setCancelled(true);
        }

        @EventHandler
        public void onEntityDeath(EntityDeathEvent event) {
            if (ArmorSpell.this.permanent) {
                return;
            }
            Iterator drops = event.getDrops().iterator();
            while (drops.hasNext()) {
                List lore;
                ItemMeta dropMeta;
                ItemStack drop = (ItemStack)drops.next();
                if (!drop.hasItemMeta() || (dropMeta = drop.getItemMeta()) == null || (lore = dropMeta.getLore()) == null || lore.isEmpty() || !((String)lore.get(lore.size() - 1)).equals(ArmorSpell.this.hiddenLore)) continue;
                drops.remove();
            }
        }

        @EventHandler
        public void onPlayerRespawn(PlayerRespawnEvent event) {
            Player player = event.getPlayer();
            if (!ArmorSpell.this.isActive((LivingEntity)player)) {
                return;
            }
            if (ArmorSpell.this.isExpired((LivingEntity)player)) {
                return;
            }
            EntityEquipment inv = player.getEquipment();
            Bukkit.getScheduler().scheduleSyncDelayedTask((Plugin)MagicSpells.plugin, () -> ArmorSpell.this.setArmor(inv));
        }

        @EventHandler
        public void onPlayerQuit(PlayerQuitEvent event) {
            Player player = event.getPlayer();
            if (!ArmorSpell.this.isActive((LivingEntity)player)) {
                return;
            }
            if (ArmorSpell.this.cancelOnLogout) {
                ArmorSpell.this.turnOff((LivingEntity)player);
            } else {
                ArmorSpell.this.removeArmor(player.getEquipment());
            }
        }

        @EventHandler
        public void onPlayerJoin(PlayerJoinEvent event) {
            Player player = event.getPlayer();
            if (!ArmorSpell.this.isActive((LivingEntity)player)) {
                return;
            }
            if (!ArmorSpell.this.isExpired((LivingEntity)player)) {
                ArmorSpell.this.setArmor(player.getEquipment());
            } else {
                ArmorSpell.this.turnOff((LivingEntity)player);
            }
        }
    }
}

