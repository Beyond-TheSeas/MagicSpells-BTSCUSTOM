/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.ChatColor
 *  org.bukkit.Location
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.Item
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.entity.EntityPickupItemEvent
 *  org.bukkit.event.entity.ItemSpawnEvent
 *  org.bukkit.event.inventory.InventoryOpenEvent
 *  org.bukkit.event.player.PlayerDropItemEvent
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.event.player.PlayerJoinEvent
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.PlayerInventory
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.instant;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.command.ScrollSpell;
import com.nisovin.magicspells.spells.command.TomeSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.InventoryUtil;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItemData;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.Vector;

public class ConjureSpell
extends InstantSpell
implements TargetedEntitySpell,
TargetedLocationSpell {
    private static ExpirationHandler expirationHandler = null;
    private final Random rand = new Random();
    private final int delay = this.getConfigInt("delay", -1);
    private int pickupDelay = this.getConfigInt("pickup-delay", 0);
    private final int requiredSlot = this.getConfigInt("required-slot", -1);
    private final int preferredSlot = this.getConfigInt("preferred-slot", -1);
    private final double expiration = this.getConfigDouble("expiration", 0.0);
    private final float randomVelocity = this.getConfigFloat("random-velocity", 0.0f);
    private final boolean offhand = this.getConfigBoolean("offhand", false);
    private final boolean autoEquip = this.getConfigBoolean("auto-equip", false);
    private final boolean stackExisting = this.getConfigBoolean("stack-existing", true);
    private final boolean itemHasGravity = this.getConfigBoolean("gravity", true);
    private final boolean addToInventory = this.getConfigBoolean("add-to-inventory", false);
    private final boolean addToEnderChest = this.getConfigBoolean("add-to-ender-chest", false);
    private final boolean ignoreMaxStackSize = this.getConfigBoolean("ignore-max-stack-size", false);
    private final boolean powerAffectsChance = this.getConfigBoolean("power-affects-chance", true);
    private final boolean dropIfInventoryFull = this.getConfigBoolean("drop-if-inventory-full", true);
    private final boolean powerAffectsQuantity = this.getConfigBoolean("power-affects-quantity", false);
    private final boolean forceUpdateInventory = this.getConfigBoolean("force-update-inventory", true);
    private final boolean calculateDropsIndividually = this.getConfigBoolean("calculate-drops-individually", true);
    private List<String> itemList = this.getConfigStringList("items", null);
    private ItemStack[] itemTypes;
    private double[] itemChances;
    private int[] itemMinQuantities;
    private int[] itemMaxQuantities;

    public ConjureSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.pickupDelay = Math.max(this.pickupDelay, 0);
    }

    @Override
    public void initialize() {
        super.initialize();
        if (this.expiration > 0.0 && expirationHandler == null) {
            expirationHandler = new ExpirationHandler();
        }
        if (this.itemList != null && !this.itemList.isEmpty()) {
            this.itemTypes = new ItemStack[this.itemList.size()];
            this.itemMinQuantities = new int[this.itemList.size()];
            this.itemMaxQuantities = new int[this.itemList.size()];
            this.itemChances = new double[this.itemList.size()];
            for (int i = 0; i < this.itemList.size(); ++i) {
                try {
                    int uses;
                    String strItemData;
                    String str = this.itemList.get(i);
                    int brackets = 0;
                    int closedBrackets = 0;
                    for (int j = 0; j < str.length(); ++j) {
                        char ch = str.charAt(j);
                        if (ch == '{') {
                            ++brackets;
                        }
                        if (ch != '}') continue;
                        ++closedBrackets;
                    }
                    if (brackets != closedBrackets) {
                        MagicSpells.error("ConjureSpell '" + this.internalName + "' has an invalid item defined (e1): " + str);
                        continue;
                    }
                    brackets = 0;
                    closedBrackets = 0;
                    String[] data = str.split(" ");
                    String[] conjureData = null;
                    StringBuilder itemData = new StringBuilder();
                    for (int j = 0; j < data.length; ++j) {
                        for (char ch : data[j].toCharArray()) {
                            if (ch == '{') {
                                ++brackets;
                            }
                            if (ch != '}') continue;
                            ++closedBrackets;
                        }
                        itemData.append(data[j]).append(" ");
                        if (brackets != closedBrackets) continue;
                        int dataLeft = data.length - j - 1;
                        conjureData = new String[dataLeft];
                        for (int d = 0; d < dataLeft; ++d) {
                            conjureData[d] = data[j + d + 1];
                        }
                        break;
                    }
                    if ((strItemData = itemData.toString().trim()).startsWith("TOME:")) {
                        String[] tomeData = strItemData.split(":");
                        TomeSpell tomeSpell = (TomeSpell)MagicSpells.getSpellByInternalName(tomeData[1]);
                        Spell spell = MagicSpells.getSpellByInternalName(tomeData[2]);
                        uses = tomeData.length > 3 ? Integer.parseInt(tomeData[3].trim()) : -1;
                        this.itemTypes[i] = tomeSpell.createTome(spell, uses, null);
                    } else if (strItemData.startsWith("SCROLL:")) {
                        String[] scrollData = strItemData.split(":");
                        ScrollSpell scrollSpell = (ScrollSpell)MagicSpells.getSpellByInternalName(scrollData[1]);
                        Spell spell = MagicSpells.getSpellByInternalName(scrollData[2]);
                        uses = scrollData.length > 3 ? Integer.parseInt(scrollData[3].trim()) : -1;
                        this.itemTypes[i] = scrollSpell.createScroll(spell, uses, null);
                    } else {
                        MagicItem magicItem = MagicItems.getMagicItemFromString(strItemData);
                        if (magicItem == null) continue;
                        this.itemTypes[i] = magicItem.getItemStack();
                    }
                    int minAmount = 1;
                    int maxAmount = 1;
                    double chance = 100.0;
                    if (conjureData == null) {
                        this.itemMinQuantities[i] = minAmount;
                        this.itemMaxQuantities[i] = maxAmount;
                        this.itemChances[i] = chance;
                        continue;
                    }
                    if (conjureData.length >= 1) {
                        String[] amount = conjureData[0].split("-");
                        if (amount.length == 1) {
                            maxAmount = minAmount = Integer.parseInt(amount[0].trim());
                        } else if (amount.length >= 2) {
                            minAmount = Integer.parseInt(amount[0].trim());
                            maxAmount = Integer.parseInt(amount[1].trim()) + 1;
                        }
                    }
                    if (conjureData.length >= 2) {
                        chance = Double.parseDouble(conjureData[1].replace("%", "").trim());
                    }
                    this.itemMinQuantities[i] = minAmount;
                    this.itemMaxQuantities[i] = maxAmount;
                    this.itemChances[i] = chance;
                    continue;
                }
                catch (Exception e) {
                    MagicSpells.error("ConjureSpell '" + this.internalName + "' has specified invalid item (e2): " + this.itemList.get(i));
                    this.itemTypes[i] = null;
                }
            }
        }
        this.itemList = null;
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (this.itemTypes == null) {
            return Spell.PostCastAction.ALREADY_HANDLED;
        }
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            if (this.delay >= 0) {
                MagicSpells.scheduleDelayedTask(() -> this.conjureItems((Player)livingEntity, power), this.delay);
            } else {
                this.conjureItems((Player)livingEntity, power);
            }
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    private void conjureItems(Player player, float power) {
        ArrayList<ItemStack> items = new ArrayList<ItemStack>();
        if (this.calculateDropsIndividually) {
            this.individual(items, power);
        } else {
            this.together(items, power);
        }
        Location loc = player.getEyeLocation().add(player.getLocation().getDirection());
        boolean updateInv = false;
        for (ItemStack item : items) {
            MagicItemData itemData = MagicItems.getMagicItemDataFromItemStack(item);
            if (itemData == null) continue;
            boolean added = false;
            PlayerInventory inv = player.getInventory();
            if (this.autoEquip && item.getAmount() == 1) {
                if (item.getType().name().endsWith("HELMET") && InventoryUtil.isNothing(inv.getHelmet())) {
                    inv.setHelmet(item);
                    added = true;
                } else if (item.getType().name().endsWith("CHESTPLATE") && InventoryUtil.isNothing(inv.getChestplate())) {
                    inv.setChestplate(item);
                    added = true;
                } else if (item.getType().name().endsWith("LEGGINGS") && InventoryUtil.isNothing(inv.getLeggings())) {
                    inv.setLeggings(item);
                    added = true;
                } else if (item.getType().name().endsWith("BOOTS") && InventoryUtil.isNothing(inv.getBoots())) {
                    inv.setBoots(item);
                    added = true;
                }
            }
            if (!added) {
                if (this.addToEnderChest) {
                    added = Util.addToInventory(player.getEnderChest(), item, this.stackExisting, this.ignoreMaxStackSize);
                }
                if (!added && this.addToInventory) {
                    ItemStack preferredItem = null;
                    MagicItemData magicItemData = null;
                    if (this.preferredSlot >= 0) {
                        preferredItem = inv.getItem(this.preferredSlot);
                        magicItemData = MagicItems.getMagicItemDataFromItemStack(preferredItem);
                    }
                    if (this.offhand) {
                        player.getEquipment().setItemInOffHand(item);
                    } else if (this.requiredSlot >= 0) {
                        ItemStack old = inv.getItem(this.requiredSlot);
                        MagicItemData oldItemData = MagicItems.getMagicItemDataFromItemStack(old);
                        if (old != null && oldItemData != null && oldItemData.equals(itemData)) {
                            item.setAmount(item.getAmount() + old.getAmount());
                        }
                        inv.setItem(this.requiredSlot, item);
                        added = true;
                        updateInv = true;
                    } else if (this.preferredSlot >= 0 && InventoryUtil.isNothing(preferredItem)) {
                        inv.setItem(this.preferredSlot, item);
                        added = true;
                        updateInv = true;
                    } else if (this.preferredSlot >= 0 && magicItemData != null && magicItemData.equals(itemData) && preferredItem.getAmount() + item.getAmount() < item.getType().getMaxStackSize()) {
                        item.setAmount(item.getAmount() + preferredItem.getAmount());
                        inv.setItem(this.preferredSlot, item);
                        added = true;
                        updateInv = true;
                    } else if (!added && (added = Util.addToInventory((Inventory)inv, item, this.stackExisting, this.ignoreMaxStackSize))) {
                        updateInv = true;
                    }
                }
                if (added || !this.dropIfInventoryFull && this.addToInventory) continue;
                Item i = player.getWorld().dropItem(loc, item);
                i.setItemStack(item);
                i.setPickupDelay(this.pickupDelay);
                i.setGravity(this.itemHasGravity);
                this.playSpellEffects(EffectPosition.SPECIAL, (Entity)i);
                continue;
            }
            updateInv = true;
        }
        if (updateInv && this.forceUpdateInventory) {
            player.updateInventory();
        }
        this.playSpellEffects(EffectPosition.CASTER, (Entity)player);
    }

    private void individual(List<ItemStack> items, float power) {
        for (int i = 0; i < this.itemTypes.length; ++i) {
            double r = this.rand.nextDouble() * 100.0;
            if (this.powerAffectsChance) {
                r /= (double)power;
            }
            if (this.itemTypes[i] == null || !(r < this.itemChances[i])) continue;
            this.addItem(i, items, power);
        }
    }

    private void together(List<ItemStack> items, float power) {
        double r = this.rand.nextDouble() * 100.0;
        double m = 0.0;
        for (int i = 0; i < this.itemTypes.length; ++i) {
            if (this.itemTypes[i] != null && r < this.itemChances[i] + m) {
                this.addItem(i, items, power);
                return;
            }
            m += this.itemChances[i];
        }
    }

    private void addItem(int i, List<ItemStack> items, float power) {
        int quant = this.itemMinQuantities[i];
        if (this.itemMaxQuantities[i] > this.itemMinQuantities[i]) {
            quant = this.rand.nextInt(this.itemMaxQuantities[i] - this.itemMinQuantities[i]) + this.itemMinQuantities[i];
        }
        if (this.powerAffectsQuantity) {
            quant = Math.round((float)quant * power);
        }
        if (quant > 0) {
            ItemStack item = this.itemTypes[i].clone();
            item.setAmount(quant);
            if (this.expiration > 0.0) {
                ConjureSpell.expirationHandler.addExpiresLine(item, this.expiration);
            }
            items.add(item);
        }
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        return this.castAtLocation(target, power);
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        ArrayList<ItemStack> items = new ArrayList<ItemStack>();
        if (this.calculateDropsIndividually) {
            this.individual(items, power);
        } else {
            this.together(items, power);
        }
        Location loc = target.clone();
        if (!BlockUtils.isAir(loc.getBlock().getType())) {
            loc.add(0.0, 1.0, 0.0);
        }
        if (!BlockUtils.isAir(loc.getBlock().getType())) {
            loc.add(0.0, 1.0, 0.0);
        }
        for (ItemStack item : items) {
            Item dropped = loc.getWorld().dropItem(loc, item);
            dropped.setItemStack(item);
            dropped.setPickupDelay(this.pickupDelay);
            if (this.randomVelocity > 0.0f) {
                Vector v = new Vector(this.rand.nextDouble() - 0.5, this.rand.nextDouble() / 2.0, this.rand.nextDouble() - 0.5);
                v.normalize().multiply(this.randomVelocity);
                dropped.setVelocity(v);
            }
            dropped.setGravity(this.itemHasGravity);
            this.playSpellEffects(EffectPosition.SPECIAL, (Entity)dropped);
        }
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        return this.castAtEntity(target, power);
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        if (!(target instanceof Player)) {
            this.castAtLocation(target.getLocation(), power);
            return true;
        }
        this.conjureItems((Player)target, power);
        return true;
    }

    @Override
    public void turnOff() {
        expirationHandler = null;
    }

    private static enum ExpirationResult {
        NO_UPDATE,
        UPDATE,
        EXPIRED;

    }

    private static class ExpirationHandler
    implements Listener {
        private final String expPrefix = ChatColor.BLACK.toString() + ChatColor.MAGIC + "MSExp:";

        private ExpirationHandler() {
            MagicSpells.registerEvents(this);
        }

        private void addExpiresLine(ItemStack item, double expireHours) {
            ItemMeta meta = item.getItemMeta();
            ArrayList<String> lore = meta.hasLore() ? new ArrayList(meta.getLore()) : new ArrayList<String>();
            long expiresAt = System.currentTimeMillis() + (long)(expireHours * 3600000.0);
            lore.add(this.getExpiresText(expiresAt));
            lore.add(this.expPrefix + expiresAt);
            meta.setLore(lore);
            item.setItemMeta(meta);
        }

        @EventHandler(priority=EventPriority.LOWEST)
        private void onJoin(PlayerJoinEvent event) {
            PlayerInventory inv = event.getPlayer().getInventory();
            this.processInventory((Inventory)inv);
            ItemStack[] armor = inv.getArmorContents();
            this.processInventoryContents(armor);
            inv.setArmorContents(armor);
        }

        @EventHandler(priority=EventPriority.LOWEST)
        private void onInvOpen(InventoryOpenEvent event) {
            this.processInventory(event.getInventory());
        }

        @EventHandler(priority=EventPriority.LOWEST)
        private void onRightClick(PlayerInteractEvent event) {
            if (!event.hasItem()) {
                return;
            }
            ItemStack item = event.getPlayer().getEquipment().getItemInMainHand();
            ExpirationResult result = this.updateExpiresLineIfNeeded(item);
            if (result == ExpirationResult.EXPIRED) {
                event.getPlayer().getEquipment().setItemInMainHand(null);
                event.setCancelled(true);
            }
        }

        @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
        private void onPickup(EntityPickupItemEvent event) {
            this.processItemDrop(event.getItem());
            if (event.getItem().isDead()) {
                event.setCancelled(true);
            }
        }

        @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
        private void onDrop(PlayerDropItemEvent event) {
            this.processItemDrop(event.getItemDrop());
        }

        @EventHandler(priority=EventPriority.LOWEST)
        private void onItemSpawn(ItemSpawnEvent event) {
            this.processItemDrop(event.getEntity());
        }

        private void processInventory(Inventory inv) {
            ItemStack[] contents = inv.getContents();
            this.processInventoryContents(contents);
            inv.setContents(contents);
        }

        private void processInventoryContents(ItemStack[] contents) {
            for (int i = 0; i < contents.length; ++i) {
                ExpirationResult result = this.updateExpiresLineIfNeeded(contents[i]);
                if (result != ExpirationResult.EXPIRED) continue;
                contents[i] = null;
            }
        }

        private boolean processItemDrop(Item drop) {
            ItemStack item = drop.getItemStack();
            ExpirationResult result = this.updateExpiresLineIfNeeded(item);
            if (result == ExpirationResult.UPDATE) {
                drop.setItemStack(item);
            } else if (result == ExpirationResult.EXPIRED) {
                drop.remove();
                return true;
            }
            return false;
        }

        private ExpirationResult updateExpiresLineIfNeeded(ItemStack item) {
            if (item == null) {
                return ExpirationResult.NO_UPDATE;
            }
            if (!item.hasItemMeta()) {
                return ExpirationResult.NO_UPDATE;
            }
            ItemMeta meta = item.getItemMeta();
            if (!meta.hasLore()) {
                return ExpirationResult.NO_UPDATE;
            }
            ArrayList<String> lore = new ArrayList<String>(meta.getLore());
            if (lore.size() < 2) {
                return ExpirationResult.NO_UPDATE;
            }
            String lastLine = (String)lore.get(lore.size() - 1);
            if (!lastLine.startsWith(this.expPrefix)) {
                return ExpirationResult.NO_UPDATE;
            }
            long expiresAt = Long.parseLong(lastLine.replace(this.expPrefix, ""));
            if (expiresAt < System.currentTimeMillis()) {
                return ExpirationResult.EXPIRED;
            }
            lore.set(lore.size() - 2, this.getExpiresText(expiresAt));
            meta.setLore(lore);
            item.setItemMeta(meta);
            return ExpirationResult.UPDATE;
        }

        private String getExpiresText(long expiresAt) {
            if (expiresAt < System.currentTimeMillis()) {
                return ChatColor.GRAY + "Expired";
            }
            double hours = (double)(expiresAt - System.currentTimeMillis()) / 3600000.0;
            if (hours / 24.0 >= 15.0) {
                return ChatColor.GRAY + "Expires in " + ChatColor.WHITE + (long)hours / 168L + ChatColor.GRAY + " weeks";
            }
            if (hours / 24.0 >= 3.0) {
                return ChatColor.GRAY + "Expires in " + ChatColor.WHITE + (long)hours / 24L + ChatColor.GRAY + " days";
            }
            if (hours >= 2.0) {
                return ChatColor.GRAY + "Expires in " + ChatColor.WHITE + (long)hours + ChatColor.GRAY + " hours";
            }
            return ChatColor.GRAY + "Expires in " + ChatColor.WHITE + '1' + ChatColor.GRAY + " hour";
        }
    }
}

